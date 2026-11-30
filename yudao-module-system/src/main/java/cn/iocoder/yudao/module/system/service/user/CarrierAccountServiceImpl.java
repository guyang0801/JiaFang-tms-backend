package cn.iocoder.yudao.module.system.service.user;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.biz.infra.logger.ApiErrorLogCommonApi;
import cn.iocoder.yudao.framework.common.biz.infra.logger.dto.ApiErrorLogCreateReqDTO;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.api.config.ConfigApi;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountQueryConditionVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountRespVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.user.UserSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dept.DeptDO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.RoleDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.dal.mysql.dept.OrganizationMapper;
import cn.iocoder.yudao.module.system.dal.mysql.user.CarrierAccountMapper;
import cn.iocoder.yudao.module.system.enums.permission.RoleCodeEnum;
import cn.iocoder.yudao.module.system.enums.permission.RoleTypeEnum;
import cn.iocoder.yudao.module.system.service.common.UserDisplayUtils;
import cn.iocoder.yudao.module.system.service.oauth2.OAuth2TokenService;
import cn.iocoder.yudao.module.system.service.permission.PermissionService;
import cn.iocoder.yudao.module.system.service.permission.RoleService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.CARRIER_ACCOUNT_ROLE_LIMIT;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.CARRIER_ACCOUNT_TYPE_MISMATCH;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.CARRIER_ACCOUNT_UPDATE_MISS;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.DEPT_NOT_FOUND;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.USER_EXPIRE_TIME_ALREADY_PAST;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.USER_INIT_PASSWORD_NOT_SET;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.USER_LOCKED_CANNOT_DELETE;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.USER_NOT_EXISTS;

/**
 * 承运商账号编排服务（方案 A：同事务原子回滚）。
 *
 * 方案 B 切换点见 {@link #compensateCreatedAccount(Long, Throwable)}：若实测确认 assignUserRole
 * 独立提交，需移除 create/update 上的 @Transactional，改为分步提交后调用该方法做无事务补偿。
 * 补偿失败必须写 infra_api_error_log 并重抛原异常，禁止裸 Mapper 删除。
 */
@Service("carrierAccountService")
@Slf4j
public class CarrierAccountServiceImpl implements CarrierAccountService {

    private static final int CARRIER_ACCOUNT_TYPE = 2;
    private static final String USER_INIT_PASSWORD_KEY = "system.user.init-password";
    private static final int MAX_ROLE_COUNT = 20;
    /** 方案 A 下仅记录评估日志；超过该规模再评估转 XML EXISTS 子查询 */
    private static final int ROLE_USER_IDS_EXISTS_THRESHOLD = 1000;

    @Resource
    private CarrierAccountMapper carrierAccountMapper;
    @Resource
    private AdminUserService adminUserService;
    @Resource
    private PermissionService permissionService;
    @Resource
    private RoleService roleService;
    @Resource
    private OrganizationMapper organizationMapper;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private OAuth2TokenService oauth2TokenService;
    @Resource
    private ConfigApi configApi;
    @Resource
    private ApiErrorLogCommonApi apiErrorLogCommonApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCarrierAccount(CarrierAccountSaveReqVO reqVO) {
        // 1. 预校验（失败零落库）
        Set<Long> roleIds = normalizeRoleIds(reqVO.getRoleIds());
        validateRoleAssign(roleIds);
        validateExpireTimeOnCreate(reqVO.getExpireTime());
        // 2. 基础字段委托原生创建；内部调用不走 Controller @Valid，密码必须显式补齐
        UserSaveReqVO userVO = toBaseUserVO(reqVO);
        userVO.setPassword(getInitPassword());
        userVO.setDeptId(resolveTenantRootDeptId()); // DEC-CA-002：固定挂当前租户根组织
        Long userId = adminUserService.createUser(userVO);
        // 3. 同事务补写承运商专属字段，行数缺失即终止
        int updated = carrierAccountMapper.updateCarrierAccountFields(
                userId, normalizeCarrierName(reqVO.getCarrierName()), reqVO.getExpireTime(), true);
        if (updated != 1) {
            throw exception(CARRIER_ACCOUNT_UPDATE_MISS);
        }
        // 4. 角色差集挂载（方案 A：与上面的写入同一事务，失败整体回滚）
        permissionService.assignUserRole(userId, roleIds);
        return userId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCarrierAccount(CarrierAccountSaveReqVO reqVO) {
        // 1. 目标范围与角色合法性
        AdminUserDO old = validateTargetAccount(reqVO.getId(), CarrierAccountAction.UPDATE);
        Set<Long> roleIds = normalizeRoleIds(reqVO.getRoleIds());
        validateRoleAssign(roleIds);
        // 2. 基本字段委托原生更新：username 强制取 DB 原值，组织/岗位保留旧值（前端不可见）
        UserSaveReqVO userVO = toBaseUserVO(reqVO);
        userVO.setId(old.getId());
        userVO.setUsername(old.getUsername());
        userVO.setDeptId(old.getDeptId());
        userVO.setPostIds(old.getPostIds());
        userVO.setRemark(old.getRemark());
        userVO.setEmail(old.getEmail());
        userVO.setSex(old.getSex());
        userVO.setAvatar(old.getAvatar());
        adminUserService.updateUser(userVO);
        // 3. 承运商字段补写；行数 0 立即终止，不继续角色/状态操作
        int updated = carrierAccountMapper.updateCarrierAccountFields(
                old.getId(), normalizeCarrierName(reqVO.getCarrierName()), reqVO.getExpireTime(), false);
        if (updated != 1) {
            throw exception(CARRIER_ACCOUNT_UPDATE_MISS);
        }
        permissionService.assignUserRole(old.getId(), roleIds);
        // 4. status 变化真实执行（到期校验 + Token 清理由原生 updateUserStatus 承接）
        if (!Objects.equals(old.getStatus(), reqVO.getStatus())) {
            adminUserService.updateUserStatus(old.getId(), reqVO.getStatus());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCarrierAccount(Long id) {
        validateTargetAccount(id, CarrierAccountAction.DELETE);
        adminUserService.deleteUser(id); // 禁止裸 Mapper 删除：保留完整副作用链
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCarrierAccountList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        // 整批原子：先全部校验，再在同一事务逐条委托原生删除，任一失败整批回滚
        Set<Long> uniqueIds = new LinkedHashSet<>(ids);
        for (Long id : uniqueIds) {
            validateTargetAccount(id, CarrierAccountAction.DELETE);
        }
        for (Long id : uniqueIds) {
            adminUserService.deleteUser(id);
        }
    }

    @Override
    public void updateCarrierAccountStatus(Long id, Integer status) {
        validateStatus(status);
        AdminUserDO user = validateTargetAccount(id, CarrierAccountAction.UPDATE_STATUS);
        if (CommonStatusEnum.ENABLE.getStatus().equals(status)
                && user.getExpireTime() != null && user.getExpireTime().isBefore(LocalDateTime.now())) {
            throw exception(USER_EXPIRE_TIME_ALREADY_PAST);
        }
        adminUserService.updateUserStatus(id, status);
    }

    @Override
    public void resetCarrierAccountPassword(Long id) {
        validateTargetAccount(id, CarrierAccountAction.RESET_PASSWORD);
        adminUserService.resetUserPassword(id);
        // 承运商为外部账号：重置后必须踢掉存量会话（原生 updateUserPassword 不清 Token）。
        // 两步非原子：密码已生效时不回滚，告警驱动管理员再次重置；明文不落任何日志。
        try {
            oauth2TokenService.removeAdminUserTokens(Collections.singletonList(id));
        } catch (Exception ex) {
            reportAlert("重置密码后清理会话失败", id, ex);
        }
    }

    @Override
    public CarrierAccountRespVO getCarrierAccount(Long id) {
        AdminUserDO user = validateTargetAccount(id, CarrierAccountAction.GET);
        List<CarrierAccountRespVO> list = toRespVO(Collections.singletonList(user));
        return CollUtil.getFirst(list);
    }

    @Override
    public PageResult<CarrierAccountRespVO> getCarrierAccountPage(CarrierAccountPageReqVO reqVO) {
        CarrierAccountPageReqVO pageReqVO = reqVO == null ? new CarrierAccountPageReqVO() : reqVO;
        // 高级搜索里的 role_ids 合并进 roleIds，统一走严格校验与并集过滤；Mapper 白名单不含该字段
        applyRoleConditions(pageReqVO);
        Set<Long> roleIds = normalizeRoleIds(pageReqVO.getRoleIds());
        if (CollUtil.isEmpty(roleIds)) {
            PageResult<AdminUserDO> page = carrierAccountMapper.selectCarrierAccountPage(pageReqVO, null);
            return new PageResult<>(toRespVO(page.getList()), page.getTotal());
        }
        validateRoleFilter(roleIds);
        Set<Long> userIds = new HashSet<>();
        for (Long roleId : roleIds) {
            Set<Long> ids = permissionService.getUserRoleIdListByRoleId(Collections.singleton(roleId));
            if (CollUtil.isNotEmpty(ids)) {
                userIds.addAll(ids);
            }
        }
        // 空并集必须短路，杜绝空 in 条件退化为全量查询
        if (userIds.isEmpty()) {
            return PageResult.empty();
        }
        if (userIds.size() > ROLE_USER_IDS_EXISTS_THRESHOLD) {
            log.warn("[CarrierAccount][getPage] 角色筛选并集 {} 超过 {}，建议评估 EXISTS 子查询",
                    userIds.size(), ROLE_USER_IDS_EXISTS_THRESHOLD);
        }
        PageResult<AdminUserDO> page = carrierAccountMapper.selectCarrierAccountPage(pageReqVO, userIds);
        return new PageResult<>(toRespVO(page.getList()), page.getTotal());
    }

    // ==================== 统一校验入口 ====================

    /** 所有单对象操作入口必过：租户隔离（TenantBaseDO 自动过滤）+ account_type=2 */
    private AdminUserDO validateTargetAccount(Long id, CarrierAccountAction action) {
        if (id == null) {
            throw exception(USER_NOT_EXISTS);
        }
        AdminUserDO user = carrierAccountMapper.selectById(id);
        if (user == null) { // 不区分不存在与跨租户，避免探测
            throw exception(USER_NOT_EXISTS);
        }
        if (!Integer.valueOf(CARRIER_ACCOUNT_TYPE).equals(user.getAccountType())) {
            throw exception(CARRIER_ACCOUNT_TYPE_MISMATCH);
        }
        if (action == CarrierAccountAction.DELETE && Integer.valueOf(1).equals(user.getLockStatus())) {
            throw exception(USER_LOCKED_CANNOT_DELETE, user.getUsername());
        }
        return user;
    }

    /** 创建/编辑的角色分配校验：去重归一化、上限、租户内存在且启用、非内置/超管 */
    private void validateRoleAssign(Collection<Long> roleIds) {
        if (CollUtil.isEmpty(roleIds)) {
            throw exception(CARRIER_ACCOUNT_ROLE_LIMIT);
        }
        validateRoleIds(roleIds);
    }

    /** 角色筛选严格校验：非法/跨租户/内置角色一律拒绝，不静默忽略 */
    private void validateRoleFilter(Collection<Long> roleIds) {
        if (CollUtil.isEmpty(roleIds)) {
            return;
        }
        validateRoleIds(roleIds);
    }

    private Set<Long> validateRoleIds(Collection<Long> roleIds) {
        Set<Long> ids = normalizeRoleIds(roleIds);
        if (ids.isEmpty() || ids.size() > MAX_ROLE_COUNT) {
            throw exception(CARRIER_ACCOUNT_ROLE_LIMIT);
        }
        roleService.validateRoleList(ids); // 存在 + 启用（RoleDO 为 TenantBaseDO，跨租户查不到）
        List<RoleDO> roles = roleService.getRoleList(ids);
        if (roles.size() != ids.size()) { // 跨租户/不存在角色严格拒绝，不泄露存在性
            throw exception(CARRIER_ACCOUNT_ROLE_LIMIT);
        }
        for (RoleDO role : roles) {
            boolean builtIn = RoleTypeEnum.SYSTEM.getType().equals(role.getType());
            boolean adminCode = RoleCodeEnum.isSuperAdmin(role.getCode())
                    || RoleCodeEnum.TENANT_ADMIN.getCode().equals(role.getCode());
            if (builtIn || adminCode) {
                throw exception(CARRIER_ACCOUNT_ROLE_LIMIT);
            }
        }
        return ids;
    }

    /** 创建时 expireTime 服务端强制校验：null=长期；非空必须严格晚于服务端当前时间 */
    private void validateExpireTimeOnCreate(LocalDateTime expireTime) {
        if (expireTime == null) {
            return;
        }
        if (!expireTime.isAfter(LocalDateTime.now())) {
            throw exception(USER_EXPIRE_TIME_ALREADY_PAST);
        }
    }

    private Long resolveTenantRootDeptId() {
        DeptDO root = organizationMapper.selectRoot(); // V3：组织管理 Mapper 的租户内根组织查询
        if (root == null || root.getId() == null) {
            throw exception(DEPT_NOT_FOUND);
        }
        return root.getId();
    }

    // ==================== 组装与工具 ====================

    private UserSaveReqVO toBaseUserVO(CarrierAccountSaveReqVO reqVO) {
        // UserSaveReqVO 不含 carrierName/expireTime/roleIds/status，按字段名自然忽略；
        // status 不外透，创建由原生固定启用，编辑走 updateUserStatus。
        return BeanUtils.toBean(reqVO, UserSaveReqVO.class);
    }

    private List<CarrierAccountRespVO> toRespVO(List<AdminUserDO> users) {
        List<CarrierAccountRespVO> list = BeanUtils.toBean(users, CarrierAccountRespVO.class);
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        Map<Long, Set<Long>> userRoleMap = new HashMap<>();
        Set<Long> allRoleIds = new HashSet<>();
        for (int i = 0; i < users.size(); i++) {
            AdminUserDO user = users.get(i);
            Set<Long> roleIds = normalizeRoleIds(permissionService.getUserRoleIdListByUserId(user.getId()));
            userRoleMap.put(user.getId(), roleIds);
            allRoleIds.addAll(roleIds);
            list.get(i).setRoleIds(roleIds);
        }
        Map<Long, RoleDO> roleMap = allRoleIds.isEmpty()
                ? Collections.emptyMap()
                : roleService.getRoleList(allRoleIds).stream()
                        .collect(Collectors.toMap(RoleDO::getId, role -> role, (a, b) -> a));
        for (CarrierAccountRespVO vo : list) {
            Set<Long> roleIds = userRoleMap.get(vo.getId());
            if (CollUtil.isEmpty(roleIds)) {
                vo.setRoleNames("");
                continue;
            }
            vo.setRoleNames(roleIds.stream()
                    .map(id -> roleMap.get(id) == null ? String.valueOf(id) : roleMap.get(id).getName())
                    .collect(Collectors.joining("、")));
        }
        Set<Long> creatorIds = list.stream()
                .map(vo -> UserDisplayUtils.parseUserId(vo.getCreator()))
                .filter(Objects::nonNull).collect(Collectors.toSet());
        UserDisplayUtils.fillCreatorNames(list, CarrierAccountRespVO::getCreator,
                CarrierAccountRespVO::setCreator, adminUserApi.getUserMap(creatorIds));
        return list;
    }

    private void applyRoleConditions(CarrierAccountPageReqVO reqVO) {
        if (CollUtil.isEmpty(reqVO.getConditions())) {
            return;
        }
        Set<Long> merged = new LinkedHashSet<>(normalizeRoleIds(reqVO.getRoleIds()));
        for (CarrierAccountQueryConditionVO condition : reqVO.getConditions()) {
            if (condition == null) {
                continue;
            }
            String field = condition.getField();
            if ("role_ids".equals(field) || "roleIds".equals(field)) {
                merged.addAll(parseRoleIds(condition.getValue()));
            }
        }
        reqVO.setRoleIds(new ArrayList<>(merged));
    }

    private Set<Long> parseRoleIds(Object value) {
        Set<Long> result = new LinkedHashSet<>();
        if (value == null) {
            return result;
        }
        Collection<?> values = value instanceof Collection
                ? (Collection<?>) value
                : Arrays.asList(String.valueOf(value).split("[,，]"));
        for (Object item : values) {
            String text = StrUtil.trim(String.valueOf(item));
            if (StrUtil.isBlank(text)) {
                continue;
            }
            try {
                result.add(Long.valueOf(text));
            } catch (NumberFormatException ex) {
                throw exception(CARRIER_ACCOUNT_ROLE_LIMIT);
            }
        }
        return result;
    }

    private Set<Long> normalizeRoleIds(Collection<Long> roleIds) {
        Set<Long> result = new LinkedHashSet<>();
        if (CollUtil.isEmpty(roleIds)) {
            return result;
        }
        roleIds.forEach(id -> {
            if (id != null) {
                result.add(id);
            }
        });
        return result;
    }

    private String normalizeCarrierName(String carrierName) {
        String value = StrUtil.trim(carrierName);
        if (StrUtil.isBlank(value)) {
            throw new IllegalArgumentException("承运商名称不能为空");
        }
        return value;
    }

    private String getInitPassword() {
        String initPassword = configApi.getConfigValueByKey(USER_INIT_PASSWORD_KEY);
        if (StrUtil.isEmpty(initPassword)) {
            throw exception(USER_INIT_PASSWORD_NOT_SET);
        }
        return initPassword;
    }

    private void validateStatus(Integer status) {
        if (!CommonStatusEnum.ENABLE.getStatus().equals(status)
                && !CommonStatusEnum.DISABLE.getStatus().equals(status)) {
            throw new IllegalArgumentException("状态只能为 0（启用）或 1（停用）");
        }
    }

    /**
     * 方案 B 切换点（当前方案 A 未调用）：若 assignUserRole 实测独立提交，
     * 需先移除 create/update 方法上的 @Transactional，再在捕获异常后调用本方法。
     * 此时 deleteUser 自身事务在无活动外层事务的情况下独立提交，补偿必然持久化；
     * 补偿失败写 infra_api_error_log + ERROR 日志，原业务异常由调用方重抛（不吞）。
     * 禁止改为 carrierAccountMapper.deleteById 等裸 Mapper 删除。
     */
    private void compensateCreatedAccount(Long userId, Throwable original) {
        if (userId == null) {
            return;
        }
        try {
            adminUserService.deleteUser(userId);
        } catch (Exception ex) {
            reportAlert("方案B补偿删除失败", userId, ex);
        }
        log.warn("[CarrierAccount][方案B补偿] 目标账号 {}，原异常：{}", userId, original.getMessage());
    }

    /** 持久化告警：补偿/会话清理等后置失败不得吞异常，先落 infra_api_error_log + ERROR 应用日志 */
    private void reportAlert(String scene, Long targetUserId, Throwable ex) {
        log.error("[CarrierAccount][{}] 失败，目标账号={}", scene, targetUserId, ex);
        try {
            ApiErrorLogCreateReqDTO dto = new ApiErrorLogCreateReqDTO();
            dto.setApplicationName("tms-backend");
            dto.setRequestMethod("CARRIER_ACCOUNT_INTERNAL");
            dto.setRequestUrl("/system/carrier-account/internal/" + scene);
            dto.setRequestParams("targetUserId=" + targetUserId); // 不记录任何密码或凭证
            dto.setUserIp("-");
            dto.setUserAgent("-");
            dto.setExceptionTime(LocalDateTime.now());
            dto.setExceptionName(ex.getClass().getName());
            dto.setExceptionClassName(ex.getClass().getName());
            dto.setExceptionFileName("CarrierAccountServiceImpl");
            dto.setExceptionMethodName(scene);
            dto.setExceptionLineNumber(0);
            dto.setExceptionStackTrace(limit(stackTrace(ex), 4000));
            dto.setExceptionRootCauseMessage(limit(String.valueOf(ex.getMessage()), 500));
            dto.setExceptionMessage(limit(scene + "，目标账号=" + targetUserId, 500));
            apiErrorLogCommonApi.createApiErrorLog(dto);
        } catch (Exception alertEx) {
            log.error("[CarrierAccount][{}] 告警持久化失败", scene, alertEx);
        }
    }

    private static String stackTrace(Throwable ex) {
        StringWriter writer = new StringWriter();
        ex.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }

    private static String limit(String value, int maxLength) {
        String text = value == null ? "" : value;
        return text.length() <= maxLength ? text : text.substring(0, maxLength);
    }

    private enum CarrierAccountAction {
        GET, UPDATE, UPDATE_STATUS, RESET_PASSWORD, DELETE
    }

}
