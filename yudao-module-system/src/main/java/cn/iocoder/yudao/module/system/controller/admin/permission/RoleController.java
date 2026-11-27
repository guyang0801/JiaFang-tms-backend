package cn.iocoder.yudao.module.system.controller.admin.permission;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RoleExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RolePageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RoleRespVO;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RoleSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RoleUsersReqVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.user.UserPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.user.UserRespVO;
import cn.iocoder.yudao.module.system.convert.user.UserConvert;
import cn.iocoder.yudao.module.system.dal.dataobject.dept.DeptDO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.RoleDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.service.common.UserDisplayUtils;
import cn.iocoder.yudao.module.system.service.dept.DeptService;
import cn.iocoder.yudao.module.system.service.permission.PermissionService;
import cn.iocoder.yudao.module.system.service.permission.RoleExportTaskService;
import cn.iocoder.yudao.module.system.service.permission.RoleService;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static java.util.Collections.singleton;

@Tag(name = "管理后台 - 角色")
@RestController
@RequestMapping("/system/role")
@Validated
public class RoleController {

    @Resource
    private RoleService roleService;
    @Resource
    private PermissionService permissionService;
    @Resource
    private RoleExportTaskService roleExportTaskService;
    @Resource
    private AdminUserService userService;
    @Resource
    private DeptService deptService;
    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建角色")
    @PreAuthorize("@ss.hasPermission('system:role:create')")
    public CommonResult<Long> createRole(@Valid @RequestBody RoleSaveReqVO createReqVO) {
        return success(roleService.createRole(createReqVO, null));
    }

    @PutMapping("/update")
    @Operation(summary = "修改角色")
    @PreAuthorize("@ss.hasPermission('system:role:update')")
    public CommonResult<Boolean> updateRole(@Valid @RequestBody RoleSaveReqVO updateReqVO) {
        roleService.updateRole(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除角色")
    @Parameter(name = "id", description = "角色编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:role:delete')")
    public CommonResult<Boolean> deleteRole(@RequestParam("id") Long id) {
        roleService.deleteRole(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除角色")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('system:role:delete')")
    public CommonResult<Boolean> deleteRoleList(@RequestParam("ids") List<Long> ids) {
        roleService.deleteRoleList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得角色信息")
    @PreAuthorize("@ss.hasPermission('system:role:query')")
    public CommonResult<RoleRespVO> getRole(@RequestParam("id") Long id) {
        RoleDO role = roleService.getRole(id);
        RoleRespVO resp = BeanUtils.toBean(role, RoleRespVO.class);
        fillOperatorNames(List.of(resp));
        return success(resp);
    }

    @GetMapping("/page")
    @Operation(summary = "获得角色分页")
    @PreAuthorize("@ss.hasPermission('system:role:query')")
    public CommonResult<PageResult<RoleRespVO>> getRolePage(RolePageReqVO pageReqVO) {
        PageResult<RoleDO> pageResult = roleService.getRolePage(pageReqVO);
        PageResult<RoleRespVO> result = BeanUtils.toBean(pageResult, RoleRespVO.class);
        // 操作人：creator/updater 数字按用户 ID 批量取昵称，system/seed 归「系统」，空归「-」
        //（公共能力 UserDisplayUtils 直接静态调用，不抽私有解析样板——对齐租户/岗位菜单禁项）
        fillOperatorNames(result.getList());
        return success(result);
    }

    @GetMapping({"/list-all-simple", "/simple-list"})
    @Operation(summary = "获取角色精简信息列表", description = "只包含被开启的角色，主要用于前端的下拉选项")
    public CommonResult<List<RoleRespVO>> getSimpleRoleList() {
        List<RoleDO> list = roleService.getRoleListByStatus(singleton(CommonStatusEnum.ENABLE.getStatus()));
        list.sort(Comparator.comparing(RoleDO::getSort));
        return success(BeanUtils.toBean(list, RoleRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出角色 Excel")
    @ApiAccessLog(operateType = EXPORT)
    @PreAuthorize("@ss.hasPermission('system:role:export')")
    public void export(HttpServletResponse response, @Validated RolePageReqVO exportReqVO) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<RoleDO> list = roleService.getRolePage(exportReqVO).getList();
        // 输出
        ExcelUtils.write(response, "角色数据.xls", "数据", RoleRespVO.class,
                BeanUtils.toBean(list, RoleRespVO.class));
    }

    // ==================== 角色成员批量配置（Q-R04/Q-R07；设计 V1.1 §4，权限码口径见设计 §4） ====================

    @GetMapping("/user-page")
    @Operation(summary = "获得角色已挂用户分页（成员抽屉/用户选择器数据源）")
    @PreAuthorize("@ss.hasPermission('system:role:query')")
    public CommonResult<PageResult<UserRespVO>> getRoleUserPage(@Valid UserPageReqVO pageReqVO) {
        // 复用用户菜单分页原语：roleId/keyword/nickname/mobile/status/conditions 均为 UserPageReqVO 原生字段（用户菜单 owner 已交付）
        PageResult<AdminUserDO> pageResult = userService.getUserPage(pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(new PageResult<>(pageResult.getTotal()));
        }
        Map<Long, DeptDO> deptMap = deptService.getDeptMap(
                convertList(pageResult.getList(), AdminUserDO::getDeptId));
        return success(new PageResult<>(
                UserConvert.INSTANCE.convertList(pageResult.getList(), deptMap), pageResult.getTotal()));
    }

    @PostMapping("/assign-users")
    @Operation(summary = "批量添加角色成员", description = "追加式不覆盖：只补插缺失绑定，保留用户原有全部角色")
    @PreAuthorize("@ss.hasPermission('system:role:update')")
    public CommonResult<Boolean> assignRoleUsers(@Valid @RequestBody RoleUsersReqVO reqVO) {
        permissionService.assignRoleUsers(reqVO.getRoleId(), reqVO.getUserIds());
        return success(true);
    }

    @DeleteMapping("/remove-user")
    @Operation(summary = "移除单个角色成员", description = "只解绑「该用户 ↔ 当前角色」")
    @PreAuthorize("@ss.hasPermission('system:role:update')")
    public CommonResult<Boolean> removeRoleUser(@RequestParam("roleId") Long roleId,
                                                @RequestParam("userId") Long userId) {
        permissionService.removeRoleUsers(roleId, singleton(userId));
        return success(true);
    }

    @DeleteMapping("/remove-users")
    @Operation(summary = "批量移除角色成员", description = "只解绑这些用户与当前角色的绑定，不影响其其他角色")
    @PreAuthorize("@ss.hasPermission('system:role:update')")
    public CommonResult<Boolean> removeRoleUsers(@RequestParam("roleId") Long roleId,
                                                 @RequestParam("userIds") List<Long> userIds) {
        permissionService.removeRoleUsers(roleId, userIds);
        return success(true);
    }

    // ==================== 异步导出任务三接口（公共 ExportTaskService 薄适配，替代同步导出接 UI） ====================

    @PostMapping("/export-task")
    @Operation(summary = "提交角色异步导出任务")
    @PreAuthorize("@ss.hasPermission('system:role:export')")
    public CommonResult<RoleExportTaskVO> createExportTask(@Valid @RequestBody RolePageReqVO reqVO) {
        return success(roleExportTaskService.submit(reqVO));
    }

    @GetMapping("/export-task/{id}")
    @Operation(summary = "查询角色异步导出任务")
    @PreAuthorize("@ss.hasPermission('system:role:export')")
    public CommonResult<RoleExportTaskVO> getExportTask(@PathVariable("id") String id) {
        return success(roleExportTaskService.get(id));
    }

    @GetMapping("/export-task/{id}/download")
    @Operation(summary = "下载角色异步导出任务结果")
    @PreAuthorize("@ss.hasPermission('system:role:export')")
    public void downloadExportTask(@PathVariable("id") String id, HttpServletResponse response) throws IOException {
        byte[] bytes = roleExportTaskService.download(id);
        if (bytes == null) {
            response.setStatus(404);
            return;
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=role-export.xlsx");
        response.getOutputStream().write(bytes);
    }

    /**
     * 操作人昵称批量填充：creator→creatorName、updater→updaterName（公共能力 UserDisplayUtils 静态调用）。
     * user id 批量收集内联完成，禁止逐行查库；解析口径在公共工具内（system/seed 归「系统」、空归「-」）。
     */
    private void fillOperatorNames(List<RoleRespVO> list) {
        Set<Long> userIds = new HashSet<>();
        for (RoleRespVO vo : list) {
            Long creatorId = UserDisplayUtils.parseUserId(vo.getCreator());
            if (creatorId != null) {
                userIds.add(creatorId);
            }
            Long updaterId = UserDisplayUtils.parseUserId(vo.getUpdater());
            if (updaterId != null) {
                userIds.add(updaterId);
            }
        }
        UserDisplayUtils.fillCreatorNames(list,
                RoleRespVO::getCreator, RoleRespVO::setCreatorName, adminUserApi.getUserMap(userIds));
        UserDisplayUtils.fillCreatorNames(list,
                RoleRespVO::getUpdater, RoleRespVO::setUpdaterName, adminUserApi.getUserMap(userIds));
    }

}
