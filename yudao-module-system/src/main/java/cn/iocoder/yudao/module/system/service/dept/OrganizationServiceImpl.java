package cn.iocoder.yudao.module.system.service.dept;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationImportExcelVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationImportRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationQueryConditionVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dept.DeptDO;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.mysql.dept.OrganizationMapper;
import cn.iocoder.yudao.module.system.service.common.ImportResult;
import cn.iocoder.yudao.module.system.service.common.RecordStatusService;
import cn.iocoder.yudao.module.system.service.common.UniqueChecker;
import cn.iocoder.yudao.module.system.service.common.UniqueChecker.UniqueScope;
import cn.iocoder.yudao.module.system.service.tenant.TenantService;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_CODE_DUPLICATE;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_CYCLE;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_DELETE_HAS_USERS;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_DEPTH_EXCEED;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_NAME_DUPLICATE;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_NAME_REQUIRED;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_NOT_EXISTS;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_PARENT_NOT_ENABLED;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_PARENT_NOT_EXISTS;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_ROOT_DELETE;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_ROOT_MOVE;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_ROOT_PARENT;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_ROOT_STOP;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.ORG_STOP_HAS_USERS;
import static cn.iocoder.yudao.module.system.enums.LogRecordConstants.*;

/**
 * 组织管理 Service 实现：根组织保护、五级深度、防环、子树级联删除等组织专属规则全部收在本类，
 * 禁止塞进公共方法；公共能力（分页/条件解析/唯一校验/启停/导入导出）直接调用 system/service/common 已登记实现。
 */
@Service
@Validated
public class OrganizationServiceImpl implements OrganizationService {

    /** 系统预置根组织编码（每租户唯一，不回收） */
    public static final String ROOT_ORG_CODE = "ORG-000";
    /** 系统硬边界：根组织为第 0 级，其下最多 5 级 */
    public static final int MAX_DEPTH = 5;

    @Resource
    private OrganizationMapper organizationMapper;

    @Resource
    private TenantService tenantService;

    @Resource
    private AdminUserApi adminUserApi;

    // ========== 查询 ==========

    @Override
    public PageResult<OrganizationRespVO> getOrganizationPage(OrganizationPageReqVO reqVO) {
        // 每租户唯一根组织：首次访问自动补建（新租户开通与存量租户脚本双保险，见 D-ORG-04）
        ensureRootOrg();
        Collection<Long> scopeIds = resolveScopeIds(reqVO.getParentScopeId());
        if (hasDepthCondition(reqVO)) {
            // depth 不落库（父链计算）：带 depth 条件时走全量 + 内存过滤，组织节点规模 ≤ 数千，可接受
            List<DeptDO> all = organizationMapper.selectPage(toNoPageReq(reqVO), scopeIds).getList();
            List<DeptDO> filtered = new ArrayList<>();
            for (DeptDO dept : all) {
                if (matchesDepthConditions(reqVO, depthOf(dept, all))) {
                    filtered.add(dept);
                }
            }
            PageResult<DeptDO> depthPage = manualPage(filtered, reqVO);
            List<OrganizationRespVO> voList = depthPage.getList().stream()
                    .map(dept -> buildRespVO(dept, all)).toList();
            return new PageResult<>(voList, depthPage.getTotal());
        }
        PageResult<DeptDO> pageResult = organizationMapper.selectPage(reqVO, scopeIds);
        List<DeptDO> all = organizationMapper.selectListAll();
        List<OrganizationRespVO> voList = pageResult.getList().stream()
                .map(dept -> buildRespVO(dept, all)).toList();
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    public List<OrganizationRespVO> getOrganizationList(OrganizationPageReqVO reqVO) {
        ensureRootOrg();
        Collection<Long> scopeIds = resolveScopeIds(reqVO.getParentScopeId());
        List<DeptDO> fetched = organizationMapper.selectPage(toNoPageReq(reqVO), scopeIds).getList();
        List<DeptDO> list = hasDepthCondition(reqVO)
                ? fetched.stream().filter(dept -> matchesDepthConditions(reqVO, depthOf(dept, fetched))).toList()
                : fetched;
        final List<DeptDO> allForFill = list;
        return list.stream().map(dept -> buildRespVO(dept, allForFill)).toList();
    }

    @Override
    public OrganizationRespVO getOrganization(Long id) {
        DeptDO dept = organizationMapper.selectById(id);
        if (dept == null) {
            throw exception(ORG_NOT_EXISTS);
        }
        return buildRespVO(dept, organizationMapper.selectListAll());
    }

    // ========== 写操作 ==========

    @Override
    @DSTransactional
    @LogRecord(type = SYSTEM_ORG_TYPE, subType = SYSTEM_ORG_CREATE_SUB_TYPE, bizNo = "{{#orgId}}",
            success = SYSTEM_ORG_CREATE_SUCCESS)
    public Long createOrganization(OrganizationSaveReqVO reqVO) {
        ensureRootOrg();
        DeptDO parent = requireValidParent(reqVO.getParentId());
        // 层级校验：新节点为叶子，父深度 + 1 ≤ 5
        validateDepth(null, parent);
        validateNameDuplicate(reqVO.getName(), parent.getId(), null);
        validateCodeDuplicate(reqVO.getCode(), null);
        DeptDO dept = BeanUtils.toBean(reqVO, DeptDO.class);
        // 空串归一化为 NULL：uk_org_code(tenant_id, code, deleted) 中空串是值，芋道种子数据存在多条 code=''，
        // 空编码必须落 NULL 才能不参与唯一索引
        dept.setCode(StrUtil.trimToNull(reqVO.getCode()));
        dept.setLeader(StrUtil.trimToNull(reqVO.getLeader()));
        dept.setRemark(StrUtil.trimToNull(reqVO.getRemark()));
        dept.setStatus(toNativeStatus(reqVO.getStatus(), CommonStatusEnum.ENABLE.getStatus()));
        dept.setParentId(parent.getId());
        organizationMapper.insert(dept);
        // 记录操作日志上下文
        LogRecordContext.putVariable("orgId", dept.getId());
        return dept.getId();
    }

    @Override
    @DSTransactional
    @LogRecord(type = SYSTEM_ORG_TYPE, subType = SYSTEM_ORG_UPDATE_SUB_TYPE, bizNo = "{{#reqVO.id}}",
            success = SYSTEM_ORG_UPDATE_SUCCESS)
    public void updateOrganization(OrganizationSaveReqVO reqVO) {
        DeptDO dept = requireOrg(reqVO.getId());
        boolean root = isRoot(dept);
        Long targetParentId = reqVO.getParentId() == null ? dept.getParentId() : reqVO.getParentId();
        if (root) {
            // 根组织保护：仅允许改名称/编码/负责人/备注/排序
            if (!Objects.equals(targetParentId, dept.getParentId())) {
                throw exception(ORG_ROOT_PARENT);
            }
            if (reqVO.getStatus() != null && !Objects.equals(reqVO.getStatus(), toFrontStatus(dept.getStatus()))) {
                throw exception(ORG_ROOT_STOP);
            }
        } else if (!Objects.equals(targetParentId, dept.getParentId())) {
            // 父节点变更：与移动同一套规则（防环 + 深度 + 目标合法）
            DeptDO parent = requireValidParent(targetParentId);
            validateDepth(dept.getId(), parent);
            dept.setParentId(parent.getId());
        }
        validateNameDuplicate(reqVO.getName(), targetParentId, dept.getId());
        validateCodeDuplicate(reqVO.getCode(), dept.getId());
        DeptDO updateObj = BeanUtils.toBean(reqVO, DeptDO.class);
        // 空串归一化为 NULL（同 create，避免空编码撞唯一索引）
        updateObj.setCode(StrUtil.trimToNull(reqVO.getCode()));
        updateObj.setLeader(StrUtil.trimToNull(reqVO.getLeader()));
        updateObj.setRemark(StrUtil.trimToNull(reqVO.getRemark()));
        if (reqVO.getStatus() != null) {
            updateObj.setStatus(toNativeStatus(reqVO.getStatus(), dept.getStatus()));
        }
        organizationMapper.updateById(updateObj);
    }

    @Override
    @DSTransactional
    @LogRecord(type = SYSTEM_ORG_TYPE, subType = SYSTEM_ORG_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = SYSTEM_ORG_DELETE_SUCCESS)
    public void deleteOrganization(Long id) {
        DeptDO dept = requireOrg(id);
        if (isRoot(dept)) {
            throw exception(ORG_ROOT_DELETE);
        }
        List<DeptDO> all = organizationMapper.selectListAll();
        Set<Long> subtreeIds = subtreeIds(dept.getId(), all);
        // 禁停口径（D-ORG-01）：子树下存在账号时拒绝删除，避免产生隐形失效账号
        validateSubtreeHasUsers(dept, subtreeIds, ORG_DELETE_HAS_USERS);
        // 整棵子树同事务逻辑删除；编码不回收，重建同编码被唯一校验拦截
        organizationMapper.delete(new LambdaQueryWrapper<DeptDO>().in(DeptDO::getId, subtreeIds));
    }

    @Override
    @LogRecord(type = SYSTEM_ORG_TYPE, subType = SYSTEM_ORG_UPDATE_STATUS_SUB_TYPE, bizNo = "{{#id}}",
            success = SYSTEM_ORG_UPDATE_STATUS_SUCCESS)
    public void updateOrganizationStatus(Long id, Integer status) {
        // 非法状态值直接忽略，避免误清空；合法口径为前端口径 1 启用 / 2 停用
        if (status == null || (status != 1 && status != 2)) {
            return;
        }
        // 启停走后端公共 RecordStatusService：守卫与错误码留组织侧，公共方法只做“校验 + 更新”
        RecordStatusService.updateStatus(id, toNativeStatus(status, null), this::validateStatusTransition,
                (rowId, nextStatus) -> organizationMapper.updateById(new DeptDO().setId(rowId).setStatus(nextStatus)));
    }

    /** 状态机守卫：根组织禁停；停用子树挂账号拒绝（D-ORG-01 禁停定案） */
    private void validateStatusTransition(Long id, Integer targetNativeStatus) {
        DeptDO dept = requireOrg(id);
        if (isRoot(dept) && CommonStatusEnum.DISABLE.getStatus().equals(targetNativeStatus)) {
            throw exception(ORG_ROOT_STOP);
        }
        if (CommonStatusEnum.DISABLE.getStatus().equals(targetNativeStatus)) {
            validateSubtreeHasUsers(dept, subtreeIds(id, organizationMapper.selectListAll()), ORG_STOP_HAS_USERS);
        }
    }

    @Override
    @DSTransactional
    @LogRecord(type = SYSTEM_ORG_TYPE, subType = SYSTEM_ORG_MOVE_SUB_TYPE, bizNo = "{{#id}}",
            success = SYSTEM_ORG_MOVE_SUCCESS)
    public void moveOrganization(Long id, Long parentId) {
        DeptDO dept = requireOrg(id);
        if (isRoot(dept)) {
            throw exception(ORG_ROOT_MOVE);
        }
        DeptDO parent = requireValidParent(parentId);
        if (subtreeIds(dept.getId(), organizationMapper.selectListAll()).contains(parent.getId())) {
            throw exception(ORG_CYCLE);
        }
        validateDepth(dept.getId(), parent);
        organizationMapper.updateById(new DeptDO().setId(dept.getId()).setParentId(parent.getId()));
    }

    // ========== 导入 ==========

    @Override
    @DSTransactional
    public OrganizationImportRespVO importOrganizationList(List<OrganizationImportExcelVO> rows) {
        ensureRootOrg();
        if (CollUtil.isEmpty(rows)) {
            return OrganizationImportRespVO.builder().successCount(0).failureRows(List.of()).build();
        }
        List<ImportResult.FailureRow> failureRows = new ArrayList<>();
        int successCount = 0;
        // 导入行按顺序落库：本行可能作为后续行的父节点（父节点编码可引用本批已导入行）
        List<DeptDO> currentTree = organizationMapper.selectListAll();
        Map<String, DeptDO> importedByCode = new HashMap<>();
        for (int i = 0; i < rows.size(); i++) {
            OrganizationImportExcelVO row = rows.get(i);
            int rowNo = i + 1;
            try {
                DeptDO parent = resolveImportParent(row, importedByCode);
                String name = StrUtil.trimToEmpty(row.getName());
                if (StrUtil.isEmpty(name)) {
                    throw exception(ORG_NAME_REQUIRED);
                }
                Integer depth = depthOf(parent, currentTree) + 1;
                if (depth > MAX_DEPTH) {
                    throw exception(ORG_DEPTH_EXCEED);
                }
                // 同级唯一（含软删行）
                Long nameOwner = organizationMapper.selectIdByNameAndParentIncludingDeleted(name, parent.getId());
                if (nameOwner != null) {
                    throw exception(ORG_NAME_DUPLICATE, name);
                }
                String code = StrUtil.trimToNull(row.getCode());
                if (code != null) {
                    Long codeOwner = organizationMapper.selectIdByCodeIncludingDeleted(code);
                    if (codeOwner != null) {
                        throw exception(ORG_CODE_DUPLICATE, code);
                    }
                }
                DeptDO dept = new DeptDO().setName(name).setParentId(parent.getId())
                        .setCode(code).setLeader(StrUtil.trimToNull(row.getLeader()))
                        .setRemark(StrUtil.trimToNull(row.getRemark()))
                        .setSort(row.getSort() == null ? 0 : Math.max(0, row.getSort()))
                        .setStatus(CommonStatusEnum.ENABLE.getStatus());
                organizationMapper.insert(dept);
                currentTree.add(dept);
                if (code != null) {
                    importedByCode.put(code, dept);
                }
                successCount++;
            } catch (Exception ex) {
                failureRows.add(ImportResult.FailureRow.builder()
                        .rowNo(rowNo).reason(ex.getMessage()).build());
            }
        }
        return OrganizationImportRespVO.builder().successCount(successCount).failureRows(failureRows).build();
    }

    // ========== 根组织初始化（D-ORG-04：懒补建覆盖新租户开通与存量租户，SQL 脚本双保险）==========

    private void ensureRootOrg() {
        if (organizationMapper.selectRoot() != null) {
            return;
        }
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        TenantDO tenant = tenantService.getTenant(tenantId);
        DeptDO root = new DeptDO()
                .setName(tenant != null ? tenant.getName() : "总部")
                .setCode(ROOT_ORG_CODE)
                .setParentId(DeptDO.PARENT_ID_ROOT)
                .setSort(0)
                .setStatus(CommonStatusEnum.ENABLE.getStatus())
                .setRemark("系统预置 0 级根组织，不可删除/停用/移动");
        organizationMapper.insert(root);
    }

    // ========== 校验与私有工具 ==========

    private DeptDO requireOrg(Long id) {
        DeptDO dept = id == null ? null : organizationMapper.selectById(id);
        if (dept == null) {
            throw exception(ORG_NOT_EXISTS);
        }
        return dept;
    }

    /** 父节点必须为当前租户内存活且启用节点；跨租户由租户拦截器隔离，视为不存在 */
    private DeptDO requireValidParent(Long parentId) {
        if (parentId == null || parentId <= 0) {
            throw exception(ORG_PARENT_NOT_EXISTS);
        }
        DeptDO parent = organizationMapper.selectById(parentId);
        if (parent == null) {
            throw exception(ORG_PARENT_NOT_EXISTS);
        }
        if (!CommonStatusEnum.ENABLE.getStatus().equals(parent.getStatus())) {
            throw exception(ORG_PARENT_NOT_ENABLED);
        }
        return parent;
    }

    /** 层级校验：父深度 + 1 +（自身子树高度，新增时为 0）≤ 5；内存父链遍历，无递归 SQL */
    private void validateDepth(Long selfId, DeptDO parent) {
        List<DeptDO> all = organizationMapper.selectListAll();
        int parentDepth = depthOf(parent, all);
        int height = selfId == null ? 0 : subtreeHeight(selfId, all);
        if (parentDepth + 1 + height > MAX_DEPTH) {
            throw exception(ORG_DEPTH_EXCEED);
        }
    }

    private void validateNameDuplicate(String name, Long parentId, Long excludeId) {
        if (StrUtil.isBlank(name)) {
            return;
        }
        UniqueChecker.check("name", StrUtil.trimToEmpty(name), excludeId, ORG_NAME_DUPLICATE,
                UniqueScope.ALL_LOGICAL_ROWS, (field, value) -> {
                    Long found = organizationMapper.selectIdByNameAndParentIncludingDeleted(
                            String.valueOf(value), parentId);
                    return found != null && !found.equals(excludeId);
                });
    }

    private void validateCodeDuplicate(String code, Long excludeId) {
        UniqueChecker.check("code", StrUtil.trimToNull(code), excludeId, ORG_CODE_DUPLICATE,
                UniqueScope.ALL_LOGICAL_ROWS, (field, value) -> {
                    Long found = organizationMapper.selectIdByCodeIncludingDeleted(String.valueOf(value));
                    return found != null && !found.equals(excludeId);
                });
    }

    /** 禁停口径（D-ORG-01）：子树下存在未删除账号时拒绝停用/删除，返回明确错误码 */
    private void validateSubtreeHasUsers(DeptDO dept, Set<Long> subtreeIds, ErrorCode errorCode) {
        if (CollUtil.isNotEmpty(adminUserApi.getUserListByDeptIds(subtreeIds))) {
            throw exception(errorCode, dept.getName());
        }
    }

    private Collection<Long> resolveScopeIds(Long parentScopeId) {
        if (parentScopeId == null || parentScopeId <= 0) {
            return null;
        }
        List<DeptDO> all = organizationMapper.selectListAll();
        Set<Long> ids = subtreeIds(parentScopeId, all);
        return ids.isEmpty() ? null : ids;
    }

    private boolean isRoot(DeptDO dept) {
        return Objects.equals(dept.getParentId(), DeptDO.PARENT_ID_ROOT);
    }

    private Set<Long> subtreeIds(Long id, List<DeptDO> all) {
        Set<Long> ids = new LinkedHashSet<>();
        ids.add(id);
        boolean changed = true;
        while (changed) {
            changed = false;
            for (DeptDO row : all) {
                if (row.getParentId() != null && ids.contains(row.getParentId()) && ids.add(row.getId())) {
                    changed = true;
                }
            }
        }
        return ids;
    }

    private int subtreeHeight(Long id, List<DeptDO> all) {
        int max = 0;
        for (DeptDO row : all) {
            if (id.equals(row.getParentId())) {
                max = Math.max(max, 1 + subtreeHeight(row.getId(), all));
            }
        }
        return max;
    }

    /** 深度按父链计算（内存遍历，防环 guard），根组织=0 */
    private Integer depthOf(DeptDO dept, List<DeptDO> all) {
        Map<Long, DeptDO> map = new HashMap<>();
        for (DeptDO row : all) {
            map.put(row.getId(), row);
        }
        int depth = 0;
        DeptDO current = dept;
        Set<Long> visited = new HashSet<>();
        while (current != null && current.getParentId() != null && current.getParentId() > 0
                && visited.add(current.getId())) {
            current = map.get(current.getParentId());
            depth++;
        }
        return depth;
    }

    /** 填充深度 / 上级路径 / 状态口径转换（库内 CommonStatusEnum 0/1 → 前端 1 启用/2 停用） */
    private OrganizationRespVO buildRespVO(DeptDO dept, List<DeptDO> all) {
        OrganizationRespVO vo = BeanUtils.toBean(dept, OrganizationRespVO.class);
        vo.setStatus(toFrontStatus(dept.getStatus()));
        vo.setDepth(depthOf(dept, all));
        vo.setParentPath(buildParentPath(dept, all));
        return vo;
    }

    private String buildParentPath(DeptDO dept, List<DeptDO> all) {
        Map<Long, DeptDO> map = new HashMap<>();
        for (DeptDO row : all) {
            map.put(row.getId(), row);
        }
        List<String> names = new ArrayList<>();
        DeptDO current = dept;
        Set<Long> visited = new HashSet<>();
        while (current != null && current.getParentId() != null && current.getParentId() > 0
                && visited.add(current.getId())) {
            current = map.get(current.getParentId());
            if (current == null) {
                break;
            }
            names.add(current.getName());
        }
        return names.isEmpty() ? "—" : String.join("/", names);
    }

    private DeptDO resolveImportParent(OrganizationImportExcelVO row,
                                       Map<String, DeptDO> importedByCode) {
        String parentCode = StrUtil.trimToNull(row.getParentCode());
        if (parentCode == null) {
            throw exception(ORG_PARENT_NOT_EXISTS);
        }
        DeptDO parent = importedByCode.get(parentCode);
        if (parent == null) {
            parent = organizationMapper.selectLiveByCode(parentCode);
        }
        if (parent == null) {
            throw exception(ORG_PARENT_NOT_EXISTS);
        }
        if (!CommonStatusEnum.ENABLE.getStatus().equals(parent.getStatus())) {
            throw exception(ORG_PARENT_NOT_ENABLED);
        }
        return parent;
    }

    private boolean hasDepthCondition(OrganizationPageReqVO reqVO) {
        return CollUtil.isNotEmpty(reqVO.getConditions()) && reqVO.getConditions().stream()
                .anyMatch(cond -> "depth".equals(cond.getField()));
    }

    private boolean matchesDepthConditions(OrganizationPageReqVO reqVO, Integer depth) {
        for (OrganizationQueryConditionVO cond : reqVO.getConditions()) {
            if (!"depth".equals(cond.getField()) || cond.getOp() == null) {
                continue;
            }
            Number value = cond.getValue() == null ? null : toNumber(cond.getValue());
            Number value2 = cond.getValue2() == null ? null : toNumber(cond.getValue2());
            int actual = depth == null ? -1 : depth;
            switch (cond.getOp()) {
                case "eq" -> { if (value == null || actual != value.intValue()) return false; }
                case "ne" -> { if (value != null && actual == value.intValue()) return false; }
                case "gt" -> { if (value == null || actual <= value.intValue()) return false; }
                case "gte" -> { if (value == null || actual < value.intValue()) return false; }
                case "lt" -> { if (value == null || actual >= value.intValue()) return false; }
                case "lte" -> { if (value == null || actual > value.intValue()) return false; }
                case "in" -> {
                    if (!conditionIn(value, actual)) return false;
                }
                case "notIn" -> {
                    if (conditionIn(value, actual)) return false;
                }
                default -> { /* 其余操作符对整型深度无语义，忽略 */ }
            }
        }
        return true;
    }

    private boolean conditionIn(Number value, int actual) {
        if (value == null) {
            return false;
        }
        for (String part : String.valueOf(value).split("[,，]")) {
            try {
                if (Integer.parseInt(part.trim()) == actual) {
                    return true;
                }
            } catch (NumberFormatException ignored) {
                // 非数字项忽略
            }
        }
        return false;
    }

    private Number toNumber(Object value) {
        if (value instanceof Number number) {
            return number;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** 前端深度条件场景：全量取数后内存分页 */
    private PageResult<DeptDO> manualPage(List<DeptDO> list, OrganizationPageReqVO reqVO) {
        long total = list.size();
        int fromIndex = (reqVO.getPageNo() - 1) * reqVO.getPageSize();
        List<DeptDO> page = fromIndex >= list.size() ? List.of()
                : list.subList(fromIndex, Math.min(fromIndex + reqVO.getPageSize(), list.size()));
        return new PageResult<>(new ArrayList<>(page), total);
    }

    private OrganizationPageReqVO toNoPageReq(OrganizationPageReqVO reqVO) {
        OrganizationPageReqVO noPage = BeanUtils.toBean(reqVO, OrganizationPageReqVO.class);
        noPage.setPageNo(1);
        noPage.setPageSize(PageParam.PAGE_SIZE_NONE);
        return noPage;
    }

    /** 库内 CommonStatusEnum（0 启用/1 停用）→ 前端口径（1 启用/2 停用） */
    private Integer toFrontStatus(Integer nativeStatus) {
        if (CommonStatusEnum.ENABLE.getStatus().equals(nativeStatus)) {
            return 1;
        }
        if (CommonStatusEnum.DISABLE.getStatus().equals(nativeStatus)) {
            return 2;
        }
        return nativeStatus;
    }

    /** 前端口径（1 启用/2 停用）→ 库内 CommonStatusEnum（0 启用/1 停用）；非法值回退默认 */
    private Integer toNativeStatus(Integer frontStatus, Integer defaultNative) {
        if (frontStatus != null && (frontStatus == 1 || frontStatus == 2)) {
            return frontStatus == 1 ? CommonStatusEnum.ENABLE.getStatus() : CommonStatusEnum.DISABLE.getStatus();
        }
        return defaultNative;
    }

}
