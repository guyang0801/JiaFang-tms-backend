package cn.iocoder.yudao.module.system.controller.admin.dept;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationImportExcelVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationImportRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationSaveReqVO;
import cn.iocoder.yudao.module.system.service.common.ImportResult;
import cn.iocoder.yudao.module.system.service.common.ExportTaskVO;
import cn.iocoder.yudao.module.system.service.dept.OrganizationExportTaskService;
import cn.iocoder.yudao.module.system.service.dept.OrganizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.IMPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 组织管理 Controller（MOD-009 菜单 02）：契约 9 端点 + 任务中心 2 端点 + 导入失败明细下载。
 * 权限码沿用芋道 system:dept:*（DEC-ORG-001，不新增）；后端菜单「部门管理」挂载本菜单。
 */
@Tag(name = "管理后台 - 组织")
@RestController
@RequestMapping("/system/organization")
@Validated
public class OrganizationController {

    @Resource
    private OrganizationService organizationService;

    @Resource
    private OrganizationExportTaskService organizationExportTaskService;

    @GetMapping("/page")
    @Operation(summary = "获得组织分页", description = "支持关键字/高级条件/左树子树范围（parentScopeId）")
    @PreAuthorize("@ss.hasPermission('system:dept:query')")
    public CommonResult<PageResult<OrganizationRespVO>> getOrganizationPage(@Valid OrganizationPageReqVO pageVO) {
        return success(organizationService.getOrganizationPage(pageVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得组织详情")
    @Parameter(name = "id", description = "组织编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('system:dept:query')")
    public CommonResult<OrganizationRespVO> getOrganization(@RequestParam("id") Long id) {
        return success(organizationService.getOrganization(id));
    }

    @PostMapping("/create")
    @Operation(summary = "新增组织", description = "父节点默认=左侧树选中节点；服务端复核层级/唯一性")
    @PreAuthorize("@ss.hasPermission('system:dept:create')")
    public CommonResult<Long> createOrganization(@Valid @RequestBody OrganizationSaveReqVO createReqVO) {
        return success(organizationService.createOrganization(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新组织", description = "根组织仅允许改名称/编码/负责人/备注/排序")
    @PreAuthorize("@ss.hasPermission('system:dept:update')")
    public CommonResult<Boolean> updateOrganization(@Valid @RequestBody OrganizationSaveReqVO updateReqVO) {
        organizationService.updateOrganization(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除组织", description = "整棵子树逻辑删除，编码不回收；根组织拒绝；子树挂账号拒绝")
    @Parameter(name = "id", description = "组织编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('system:dept:delete')")
    public CommonResult<Boolean> deleteOrganization(@RequestParam("id") Long id) {
        organizationService.deleteOrganization(id);
        return success(true);
    }

    @PutMapping("/toggle")
    @Operation(summary = "启停组织", description = "前端口径 status：1 启用 / 2 停用；根组织拒绝停用；停用子树挂账号拒绝")
    @Parameter(name = "id", description = "组织编号", required = true, example = "1")
    @Parameter(name = "status", description = "目标状态（1 启用 / 2 停用）", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('system:dept:update')")
    public CommonResult<Boolean> updateOrganizationStatus(@RequestParam("id") Long id,
                                                          @RequestParam("status") Integer status) {
        organizationService.updateOrganizationStatus(id, status);
        return success(true);
    }

    @PutMapping("/move")
    @Operation(summary = "移动组织", description = "防环 + 深度校验 + 审计；根组织拒绝；目标必须为当前租户内启用节点")
    @Parameter(name = "id", description = "组织编号", required = true, example = "1")
    @Parameter(name = "parentId", description = "目标父节点编号", required = true, example = "2")
    @PreAuthorize("@ss.hasPermission('system:dept:update')")
    public CommonResult<Boolean> moveOrganization(@RequestParam("id") Long id,
                                                  @RequestParam("parentId") Long parentId) {
        organizationService.moveOrganization(id, parentId);
        return success(true);
    }

    @PostMapping("/import")
    @Operation(summary = "批量导入组织", description = "7 列模板，按行校验失败行单独拒绝，不整批失败；导入组织为启用")
    @PreAuthorize("@ss.hasPermission('system:dept:create')")
    @ApiAccessLog(operateType = IMPORT)
    public CommonResult<OrganizationImportRespVO> importOrganization(@RequestParam("file") MultipartFile file) throws IOException {
        List<OrganizationImportExcelVO> rows = ExcelUtils.read(file, OrganizationImportExcelVO.class);
        return success(organizationService.importOrganizationList(rows));
    }

    @PostMapping("/import-failure-export")
    @Operation(summary = "下载组织导入失败明细 Excel", description = "失败明细由前端回传导入接口返回的 failureRows，服务端统一用公共 ImportResult 生成文件")
    @PreAuthorize("@ss.hasPermission('system:dept:create')")
    @ApiAccessLog(operateType = EXPORT)
    public void downloadImportFailure(@RequestBody List<ImportResult.FailureRow> failureRows,
                                      HttpServletResponse response) throws IOException {
        ImportResult.downloadFailureExcel(response, failureRows == null ? List.of() : failureRows);
    }

    @PostMapping("/export")
    @Operation(summary = "提交组织异步导出任务", description = "任务中心异步生成 .xlsx，仅当前租户，含上级路径与深度；空数据生成空模板")
    @PreAuthorize("@ss.hasPermission('system:dept:query')")
    public CommonResult<ExportTaskVO> createOrganizationExportTask(@Valid @RequestBody OrganizationPageReqVO reqVO) {
        return success(organizationExportTaskService.submit(reqVO));
    }

    @GetMapping("/export/{id}")
    @Operation(summary = "查询组织异步导出任务")
    @Parameter(name = "id", description = "任务编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:dept:query')")
    public CommonResult<ExportTaskVO> getOrganizationExportTask(@PathVariable("id") String id) {
        return success(organizationExportTaskService.get(id));
    }

    @GetMapping("/export/download")
    @Operation(summary = "下载组织异步导出任务结果", description = "带提交人归属校验，猜他人任务 ID 被拒绝")
    @Parameter(name = "id", description = "任务编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:dept:query')")
    public void downloadOrganizationExportTask(@RequestParam("id") String id,
                                               HttpServletResponse response) throws IOException {
        byte[] bytes = organizationExportTaskService.download(id);
        if (bytes == null) {
            response.setStatus(404);
            return;
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=organization-export.xlsx");
        response.getOutputStream().write(bytes);
    }

}
