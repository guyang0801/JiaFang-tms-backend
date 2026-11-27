package cn.iocoder.yudao.module.system.service.tenant;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.iocoder.yudao.module.system.enums.tenant.TenantStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.datapermission.core.annotation.DataPermission;
import cn.iocoder.yudao.framework.datapermission.core.util.DataPermissionUtils;
import cn.iocoder.yudao.framework.tenant.config.TenantProperties;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RoleSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantImportExcelVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantImportRespVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantSaveReqVO;
import cn.iocoder.yudao.module.system.convert.tenant.TenantConvert;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.MenuDO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.RoleDO;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantPackageDO;
import cn.iocoder.yudao.module.system.dal.mysql.tenant.TenantMapper;
import cn.iocoder.yudao.module.system.enums.permission.RoleCodeEnum;
import cn.iocoder.yudao.module.system.enums.permission.RoleTypeEnum;
import cn.iocoder.yudao.module.system.service.common.ImportResult;
import cn.iocoder.yudao.module.system.service.common.RecordStatusService;
import cn.iocoder.yudao.module.system.service.common.UniqueChecker;
import cn.iocoder.yudao.module.system.service.common.UniqueChecker.UniqueScope;
import cn.iocoder.yudao.module.system.service.permission.MenuService;
import cn.iocoder.yudao.module.system.service.permission.PermissionService;
import cn.iocoder.yudao.module.system.service.permission.RoleService;
import cn.iocoder.yudao.module.system.service.tenant.handler.TenantInfoHandler;
import cn.iocoder.yudao.module.system.service.tenant.handler.TenantMenuHandler;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.system.enums.LogRecordConstants.*;
import static java.util.Collections.singleton;

/**
 * 租户 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class TenantServiceImpl implements TenantService {

    @SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
    @Autowired(required = false) // 由于 yudao.tenant.enable 配置项，可以关闭多租户的功能，所以这里只能不强制注入
    private TenantProperties tenantProperties;

    @Resource
    private TenantMapper tenantMapper;

    @Resource
    private TenantPackageService tenantPackageService;
    @Resource
    @Lazy // 延迟，避免循环依赖报错
    private AdminUserService userService;
    @Resource
    private RoleService roleService;
    @Resource
    private MenuService menuService;
    @Resource
    private PermissionService permissionService;

    @Override
    public List<Long> getTenantIdList() {
        List<TenantDO> tenants = tenantMapper.selectList();
        return CollectionUtils.convertList(tenants, TenantDO::getId);
    }

    @Override
    public void validTenant(Long id) {
        TenantDO tenant = getTenant(id);
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (!TenantStatusEnum.isEnabled(tenant.getStatus())) {
            throw exception(TENANT_DISABLE, tenant.getName());
        }
        if (DateUtils.isExpired(tenant.getExpireTime())) {
            throw exception(TENANT_EXPIRE, tenant.getName());
        }
    }

    @Override
    @DSTransactional // 多数据源，使用 @DSTransactional 保证本地事务，以及数据源的切换
    @DataPermission(enable = false) // 参见 https://gitee.com/zhijiantianya/ruoyi-vue-pro/pulls/1154 说明
    @LogRecord(type = SYSTEM_TENANT_TYPE, subType = SYSTEM_TENANT_CREATE_SUB_TYPE, bizNo = "{{#tenantId}}",
            success = SYSTEM_TENANT_CREATE_SUCCESS)
    public Long createTenant(TenantSaveReqVO createReqVO) {
        // 校验租户编码是否重复（编码即登录标识，删除不回收）
        validTenantCodeDuplicate(createReqVO.getCode(), null);
        // 校验租户名称是否重复
        validTenantNameDuplicate(createReqVO.getName(), null);
        // 校验套餐被禁用
        TenantPackageDO tenantPackage = tenantPackageService.validTenantPackage(createReqVO.getPackageId());

        // 创建租户：未传状态时置「待启用」
        if (createReqVO.getStatus() == null) {
            createReqVO.setStatus(TenantStatusEnum.WAIT_ENABLE.getStatus());
        }
        TenantDO tenant = BeanUtils.toBean(createReqVO, TenantDO.class);
        tenantMapper.insert(tenant);
        // 记录操作日志上下文
        LogRecordContext.putVariable("tenantId", tenant.getId());
        // 创建租户的管理员
        TenantUtils.execute(tenant.getId(), () -> {
            // 创建角色
            Long roleId = createRole(tenantPackage);
            // 创建用户，并分配角色
            Long userId = createUser(roleId, createReqVO);
            // 修改租户的管理员
            tenantMapper.updateById(new TenantDO().setId(tenant.getId()).setContactUserId(userId));
        });
        return tenant.getId();
    }

    @Override
    public TenantImportRespVO importTenantList(List<TenantImportExcelVO> importRows) {
        if (CollUtil.isEmpty(importRows)) {
            return TenantImportRespVO.builder().successCount(0).skipCount(0)
                    .failureRows(new ArrayList<>()).build();
        }
        Map<String, Long> packageMap = new HashMap<>();
        tenantPackageService.getTenantPackageListByStatus(cn.iocoder.yudao.framework.common.enums.CommonStatusEnum.ENABLE.getStatus())
                .forEach(item -> packageMap.put(item.getName(), item.getId()));

        List<ImportResult.FailureRow> failureRows = new ArrayList<>();
        Set<String> seenCodes = new java.util.HashSet<>();
        Set<String> seenNames = new java.util.HashSet<>();
        int successCount = 0;
        for (int i = 0; i < importRows.size(); i++) {
            int rowNo = i + 1;
            TenantImportExcelVO row = importRows.get(i);
            try {
                if (row == null || cn.hutool.core.util.StrUtil.isBlank(row.getCode())
                        || cn.hutool.core.util.StrUtil.isBlank(row.getName())
                        || cn.hutool.core.util.StrUtil.isBlank(row.getContactName())
                        || cn.hutool.core.util.StrUtil.isBlank(row.getContactMobile())
                        || cn.hutool.core.util.StrUtil.isBlank(row.getPackageName())) {
                    throw new IllegalArgumentException("编码、名称、联系人、联系手机、租户套餐均必填");
                }
                if (!row.getContactMobile().matches("^1\\d{10}$")) {
                    throw new IllegalArgumentException("联系手机须为 11 位数字");
                }
                if (!seenCodes.add(row.getCode())) {
                    throw new IllegalArgumentException("本次导入中租户编码重复：" + row.getCode());
                }
                if (!seenNames.add(row.getName())) {
                    throw new IllegalArgumentException("本次导入中租户名称重复：" + row.getName());
                }
                Long packageId = packageMap.get(row.getPackageName());
                if (packageId == null) {
                    throw new IllegalArgumentException("租户套餐不存在或已禁用：" + row.getPackageName());
                }
                LocalDateTime expireTime = cn.hutool.core.util.StrUtil.isBlank(row.getExpireTime())
                        ? LocalDate.of(2099, 12, 31).atStartOfDay()
                        : LocalDate.parse(row.getExpireTime()).atStartOfDay();

                TenantSaveReqVO reqVO = new TenantSaveReqVO();
                reqVO.setCode(row.getCode());
                reqVO.setName(row.getName());
                reqVO.setContactName(row.getContactName());
                reqVO.setContactMobile(row.getContactMobile());
                reqVO.setStatus(TenantStatusEnum.WAIT_ENABLE.getStatus());
                reqVO.setPackageId(packageId);
                reqVO.setAccountCount(row.getAccountCount() == null ? 500 : row.getAccountCount());
                reqVO.setExpireTime(expireTime);
                reqVO.setRemark(cn.hutool.core.util.StrUtil.maxLength(row.getRemark(), 200));
                // 导入模板不包含管理员账号：用联系手机生成全局唯一登录名，初始密码由系统生成并按既有短信链路下发
                reqVO.setUsername(row.getContactMobile());
                reqVO.setPassword(cn.hutool.core.util.RandomUtil.randomStringUpper(8));
                createTenant(reqVO);
                successCount++;
            } catch (Exception ex) {
                failureRows.add(ImportResult.FailureRow.builder()
                        .rowNo(rowNo)
                        .reason(ex.getMessage())
                        .build());
            }
        }
        return TenantImportRespVO.builder()
                .successCount(successCount)
                .skipCount(failureRows.size())
                .failureRows(failureRows)
                .build();
    }

    @Override
    @LogRecord(type = SYSTEM_TENANT_TYPE, subType = SYSTEM_TENANT_UPDATE_STATUS_SUB_TYPE, bizNo = "{{#id}}",
            success = SYSTEM_TENANT_UPDATE_STATUS_SUCCESS)
    public void updateTenantStatus(Long id, Integer status) {
        // 启停走后端公共 RecordStatusService：守卫与错误码留租户侧，公共方法只做“校验 + 更新”
        RecordStatusService.updateStatus(id, status, this::validateTenantStatusTransition,
                (rowId, nextStatus) -> tenantMapper.updateById(new TenantDO().setId(rowId).setStatus(nextStatus)));
    }

    /** 状态机守卫：平台租户禁改 + 目标状态合法性；有在途业务禁停的判定留 D-T-01 接入后在此追加 */
    private void validateTenantStatusTransition(Long id, Integer status) {
        validateUpdateTenant(id);
        if (!Arrays.asList(TenantStatusEnum.ARRAYS).contains(status)) {
            throw exception(TENANT_STATUS_INVALID);
        }
    }

    private Long createUser(Long roleId, TenantSaveReqVO createReqVO) {
        // 创建用户
        Long userId = userService.createUser(TenantConvert.INSTANCE.convert02(createReqVO));
        // 分配角色
        permissionService.assignUserRole(userId, singleton(roleId));
        return userId;
    }

    private Long createRole(TenantPackageDO tenantPackage) {
        // 创建角色
        RoleSaveReqVO reqVO = new RoleSaveReqVO();
        reqVO.setName(RoleCodeEnum.TENANT_ADMIN.getName()).setCode(RoleCodeEnum.TENANT_ADMIN.getCode())
                .setSort(0).setRemark("系统自动生成");
        Long roleId = roleService.createRole(reqVO, RoleTypeEnum.SYSTEM.getType());
        // 分配权限
        permissionService.assignRoleMenu(roleId, tenantPackage.getMenuIds());
        return roleId;
    }

    @Override
    @DSTransactional // 多数据源，使用 @DSTransactional 保证本地事务，以及数据源的切换
    @LogRecord(type = SYSTEM_TENANT_TYPE, subType = SYSTEM_TENANT_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}",
            success = SYSTEM_TENANT_UPDATE_SUCCESS)
    public void updateTenant(TenantSaveReqVO updateReqVO) {
        // 校验存在
        TenantDO tenant = validateUpdateTenant(updateReqVO.getId());
        // 校验租户编码是否重复（编辑态编码只读，但服务端仍兜底）
        validTenantCodeDuplicate(updateReqVO.getCode(), updateReqVO.getId());
        // 校验租户名称是否重复
        validTenantNameDuplicate(updateReqVO.getName(), updateReqVO.getId());
        // 校验套餐被禁用
        TenantPackageDO tenantPackage = tenantPackageService.validTenantPackage(updateReqVO.getPackageId());
        // D-T-07：账号额度下调至已有账号数以下必须显式拦截；套餐只决定菜单权限、降级不在此拦截
        if (updateReqVO.getAccountCount() != null) {
            // 计数须同时切租户上下文 + 忽略数据权限：否则 self 规则会把跨租户计数清零（S6 实测缺陷）
            Long usedCount = TenantUtils.execute(tenant.getId(),
                    () -> DataPermissionUtils.executeIgnore(
                            () -> userService.getUserCountByTenant(tenant.getId())));
            if (updateReqVO.getAccountCount() < usedCount) {
                throw exception(TENANT_ACCOUNT_COUNT_LOWER_THAN_USED, usedCount);
            }
        }

        // 更新租户
        TenantDO updateObj = BeanUtils.toBean(updateReqVO, TenantDO.class);
        tenantMapper.updateById(updateObj);
        // 如果套餐发生变化，则修改其角色的权限
        if (ObjectUtil.notEqual(tenant.getPackageId(), updateReqVO.getPackageId())) {
            updateTenantRoleMenu(tenant.getId(), tenantPackage.getMenuIds());
        }
    }

    private void validTenantCodeDuplicate(String code, Long id) {
        UniqueChecker.check("code", code, id, TENANT_CODE_DUPLICATE, UniqueScope.ALL_LOGICAL_ROWS,
                (field, value) -> {
                    Long found = tenantMapper.selectIdByCodeIncludingDeleted(String.valueOf(value));
                    return found != null && !found.equals(id);
                });
    }

    private void validTenantNameDuplicate(String name, Long id) {
        UniqueChecker.check("name", name, id, TENANT_NAME_DUPLICATE, UniqueScope.ALL_LOGICAL_ROWS,
                (field, value) -> {
                    Long found = tenantMapper.selectIdByNameIncludingDeleted(String.valueOf(value));
                    return found != null && !found.equals(id);
                });
    }

    @Override
    @DSTransactional
    public void updateTenantRoleMenu(Long tenantId, Set<Long> menuIds) {
        TenantUtils.execute(tenantId, () -> {
            // 获得所有角色
            List<RoleDO> roles = roleService.getRoleList();
            roles.forEach(role -> Assert.isTrue(tenantId.equals(role.getTenantId()), "角色({}/{}) 租户不匹配",
                    role.getId(), role.getTenantId(), tenantId)); // 兜底校验
            // 重新分配每个角色的权限
            roles.forEach(role -> {
                // 如果是租户管理员，重新分配其权限为租户套餐的权限
                if (Objects.equals(role.getCode(), RoleCodeEnum.TENANT_ADMIN.getCode())) {
                    permissionService.assignRoleMenu(role.getId(), menuIds);
                    log.info("[updateTenantRoleMenu][租户管理员({}/{}) 的权限修改为({})]", role.getId(), role.getTenantId(), menuIds);
                    return;
                }
                // 如果是其他角色，则去掉超过套餐的权限
                Set<Long> roleMenuIds = permissionService.getRoleMenuListByRoleId(role.getId());
                roleMenuIds = CollUtil.intersectionDistinct(roleMenuIds, menuIds);
                permissionService.assignRoleMenu(role.getId(), roleMenuIds);
                log.info("[updateTenantRoleMenu][角色({}/{}) 的权限修改为({})]", role.getId(), role.getTenantId(), roleMenuIds);
            });
        });
    }

    @Override
    @LogRecord(type = SYSTEM_TENANT_TYPE, subType = SYSTEM_TENANT_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = SYSTEM_TENANT_DELETE_SUCCESS)
    public void deleteTenant(Long id) {
        // 校验：平台租户/启用中租户不可删除
        validateDeleteTenant(id);
        tenantMapper.deleteById(id);
    }

    @Override
    @LogRecord(type = SYSTEM_TENANT_TYPE, subType = SYSTEM_TENANT_DELETE_LIST_SUB_TYPE, bizNo = "{{#ids.get(0)}}",
            success = SYSTEM_TENANT_DELETE_LIST_SUCCESS)
    public void deleteTenantList(List<Long> ids) {
        ids.forEach(this::validateDeleteTenant);
        tenantMapper.deleteByIds(ids);
    }

    private void validateDeleteTenant(Long id) {
        TenantDO tenant = validateUpdateTenant(id);
        if (TenantStatusEnum.isEnabled(tenant.getStatus())) {
            throw exception(TENANT_CAN_NOT_DELETE_ENABLED);
        }
    }

    private TenantDO validateUpdateTenant(Long id) {
        TenantDO tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        // 平台租户（集团总部本体）不允许修改/删除，口径与前端 isPlatformTenant(row.id === 1) 一致
        if (isPlatformTenant(tenant)) {
            throw exception(TENANT_CAN_NOT_UPDATE_SYSTEM);
        }
        return tenant;
    }

    @Override
    public TenantDO getTenant(Long id) {
        return tenantMapper.selectById(id);
    }

    @Override
    public PageResult<TenantDO> getTenantPage(TenantPageReqVO pageReqVO) {
        return tenantMapper.selectPage(pageReqVO);
    }

    @Override
    public TenantDO getTenantByName(String name) {
        return tenantMapper.selectByName(name);
    }

    @Override
    public TenantDO getTenantByCode(String code) {
        return tenantMapper.selectByCode(code);
    }

    @Override
    public TenantDO getTenantByWebsite(String website) {
        List<TenantDO> tenants = tenantMapper.selectListByWebsite(website);
        return CollUtil.getFirst(tenants);
    }

    @Override
    public Long getTenantCountByPackageId(Long packageId) {
        return tenantMapper.selectCountByPackageId(packageId);
    }

    @Override
    public List<TenantDO> getTenantListByPackageId(Long packageId) {
        return tenantMapper.selectListByPackageId(packageId);
    }

    @Override
    public List<TenantDO> getTenantListByStatus(Integer status) {
        return tenantMapper.selectListByStatus(status);
    }

    @Override
    public void handleTenantInfo(TenantInfoHandler handler) {
        // 如果禁用，则不执行逻辑
        if (isTenantDisable()) {
            return;
        }
        // 获得租户
        TenantDO tenant = getTenant(TenantContextHolder.getRequiredTenantId());
        // 执行处理器
        handler.handle(tenant);
    }

    @Override
    public void handleTenantMenu(TenantMenuHandler handler) {
        // 如果禁用，则不执行逻辑
        if (isTenantDisable()) {
            return;
        }
        // 获得租户，然后获得菜单
        TenantDO tenant = getTenant(TenantContextHolder.getRequiredTenantId());
        Set<Long> menuIds;
        if (isSystemTenant(tenant)) { // 系统租户，菜单是全量的
            menuIds = CollectionUtils.convertSet(menuService.getMenuList(), MenuDO::getId);
        } else {
            menuIds = tenantPackageService.getTenantPackage(tenant.getPackageId()).getMenuIds();
        }
        // 执行处理器
        handler.handle(menuIds);
    }

    private static boolean isPlatformTenant(TenantDO tenant) {
        return Objects.equals(tenant.getId(), 1L);
    }

    private static boolean isSystemTenant(TenantDO tenant) {
        return Objects.equals(tenant.getPackageId(), TenantDO.PACKAGE_ID_SYSTEM);
    }

    private boolean isTenantDisable() {
        return tenantProperties == null || Boolean.FALSE.equals(tenantProperties.getEnable());
    }

}
