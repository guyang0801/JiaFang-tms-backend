package cn.iocoder.yudao.module.system.controller.admin.tenant;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.enums.tenant.TenantStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantImportExcelVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantImportRespVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantRespVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.service.common.ImportResult;
import cn.iocoder.yudao.module.system.service.common.UserDisplayUtils;
import cn.iocoder.yudao.module.system.service.tenant.TenantExportTaskService;
import cn.iocoder.yudao.module.system.service.tenant.TenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.IMPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;

@Tag(name = "管理后台 - 租户")
@RestController
@RequestMapping("/system/tenant")
@Validated
public class TenantController {

    @Resource
    private TenantService tenantService;

    @Resource
    private TenantExportTaskService tenantExportTaskService;

    @Resource
    private AdminUserApi adminUserApi;

    @GetMapping("/get-id-by-name")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "使用租户名，获得租户编号", description = "登录界面，根据用户的租户名，获得租户编号")
    @Parameter(name = "name", description = "租户名", required = true, example = "1024")
    public CommonResult<Long> getTenantIdByName(@RequestParam("name") String name) {
        TenantDO tenant = tenantService.getTenantByName(name);
        return success(tenant != null ? tenant.getId() : null);
    }

    @GetMapping("/get-id-by-code")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "使用租户编码，获得租户编号", description = "登录界面，根据用户的租户编码，获得租户编号")
    @Parameter(name = "code", description = "租户编码", required = true, example = "JH-TJ-001")
    public CommonResult<Long> getTenantIdByCode(@RequestParam("code") String code) {
        TenantDO tenant = tenantService.getTenantByCode(code);
        return success(tenant != null ? tenant.getId() : null);
    }

    @GetMapping({ "simple-list" })
    @PermitAll
    @TenantIgnore
    @Operation(summary = "获取租户精简信息列表", description = "只包含被开启的租户，用于【首页】功能的选择租户选项")
    public CommonResult<List<TenantRespVO>> getTenantSimpleList() {
        List<TenantDO> list = tenantService.getTenantListByStatus(TenantStatusEnum.ENABLE.getStatus());
        return success(convertList(list, tenantDO ->
                new TenantRespVO().setId(tenantDO.getId()).setName(tenantDO.getName())));
    }

    @GetMapping("/get-by-website")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "使用域名，获得租户信息", description = "登录界面，根据用户的域名，获得租户信息")
    @Parameter(name = "website", description = "域名", required = true, example = "www.iocoder.cn")
    public CommonResult<TenantRespVO> getTenantByWebsite(
            @RequestParam("website") @Pattern(regexp = "^[a-zA-Z0-9.-]+(:\\d{1,5})?$", message = "网站域名格式不正确") String website) {
        TenantDO tenant = tenantService.getTenantByWebsite(website);
        if (tenant == null || !TenantStatusEnum.isEnabled(tenant.getStatus())) {
            return success(null);
        }
        return success(new TenantRespVO().setId(tenant.getId()).setName(tenant.getName()));
    }

    @PostMapping("/create")
    @Operation(summary = "创建租户")
    @PreAuthorize("@ss.hasPermission('system:tenant:create')")
    public CommonResult<Long> createTenant(@Valid @RequestBody TenantSaveReqVO createReqVO) {
        return success(tenantService.createTenant(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新租户")
    @PreAuthorize("@ss.hasPermission('system:tenant:update')")
    public CommonResult<Boolean> updateTenant(@Valid @RequestBody TenantSaveReqVO updateReqVO) {
        tenantService.updateTenant(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除租户")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:tenant:delete')")
    public CommonResult<Boolean> deleteTenant(@RequestParam("id") Long id) {
        tenantService.deleteTenant(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @Operation(summary = "批量删除租户")
    @PreAuthorize("@ss.hasPermission('system:tenant:delete')")
    public CommonResult<Boolean> deleteTenantList(@RequestParam("ids") List<Long> ids) {
        tenantService.deleteTenantList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得租户")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:tenant:query')")
    public CommonResult<TenantRespVO> getTenant(@RequestParam("id") Long id) {
        TenantDO tenant = tenantService.getTenant(id);
        return success(BeanUtils.toBean(tenant, TenantRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得租户分页")
    @PreAuthorize("@ss.hasPermission('system:tenant:query')")
    public CommonResult<PageResult<TenantRespVO>> getTenantPage(@Valid TenantPageReqVO pageVO) {
        PageResult<TenantDO> pageResult = tenantService.getTenantPage(pageVO);
        PageResult<TenantRespVO> result = BeanUtils.toBean(pageResult, TenantRespVO.class);
        fillCreatorNames(result.getList());
        return success(result);
    }

    /** 创建人字段是 varchar：数字按用户 ID 取昵称，system/seed 归为「系统」，其余原样展示 */
    private void fillCreatorNames(List<TenantRespVO> list) {
        Set<Long> userIds = new HashSet<>();
        for (TenantRespVO vo : list) {
            Long userId = UserDisplayUtils.parseUserId(vo.getCreator());
            if (userId != null) {
                userIds.add(userId);
            }
        }
        UserDisplayUtils.fillCreatorNames(list, TenantRespVO::getCreator, TenantRespVO::setCreatorName,
                adminUserApi.getUserMap(userIds));
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新租户状态（启停）")
    @Parameter(name = "id", description = "租户编号", required = true, example = "1")
    @Parameter(name = "status", description = "目标状态（0 待启用 / 1 启用 / 2 停用）", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('system:tenant:update')")
    public CommonResult<Boolean> updateTenantStatus(@RequestParam("id") Long id,
                                                    @RequestParam("status") Integer status) {
        tenantService.updateTenantStatus(id, status);
        return success(true);
    }

    @GetMapping("/get-import-template")
    @Operation(summary = "获得租户导入模板")
    @PreAuthorize("@ss.hasPermission('system:tenant:create')")
    public void importTemplate(HttpServletResponse response) throws IOException {
        List<TenantImportExcelVO> list = Arrays.asList(
                TenantImportExcelVO.builder().code("JH-TJ-001").name("天津分公司").contactName("张三")
                        .contactMobile("13800000001").packageName("分公司套餐").accountCount(500)
                        .expireTime("2099-12-31").remark("示例数据，导入前请删除").build()
        );
        ExcelUtils.write(response, "租户导入模板.xls", "租户", TenantImportExcelVO.class, list);
    }

    @PostMapping("/import")
    @Operation(summary = "批量导入租户")
    @PreAuthorize("@ss.hasPermission('system:tenant:create')")
    @ApiAccessLog(operateType = IMPORT)
    public CommonResult<TenantImportRespVO> importTenant(@RequestParam("file") MultipartFile file) throws IOException {
        List<TenantImportExcelVO> rows = ExcelUtils.read(file, TenantImportExcelVO.class);
        return success(tenantService.importTenantList(rows));
    }

    @PostMapping("/import-failure-export")
    @Operation(summary = "下载租户导入失败明细 Excel")
    @PreAuthorize("@ss.hasPermission('system:tenant:create')")
    @ApiAccessLog(operateType = EXPORT)
    public void downloadImportFailure(@RequestBody List<ImportResult.FailureRow> failureRows,
                                      HttpServletResponse response) throws IOException {
        // 失败明细由前端回传导入接口返回的 failureRows，服务端统一用公共 ImportResult 生成文件，保证格式收口
        ImportResult.downloadFailureExcel(response, failureRows == null ? List.of() : failureRows);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出租户 Excel（同步，仅供兼容；页面统一走异步任务）")
    @PreAuthorize("@ss.hasPermission('system:tenant:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportTenantExcel(@Valid TenantPageReqVO exportReqVO, HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<TenantDO> list = tenantService.getTenantPage(exportReqVO).getList();
        ExcelUtils.write(response, "租户.xls", "数据", TenantRespVO.class,
                BeanUtils.toBean(list, TenantRespVO.class));
    }

    @PostMapping("/export-task")
    @Operation(summary = "提交租户异步导出任务")
    @PreAuthorize("@ss.hasPermission('system:tenant:export')")
    public CommonResult<TenantExportTaskVO> createExportTask(@Valid @RequestBody TenantPageReqVO reqVO) {
        return success(tenantExportTaskService.submit(reqVO));
    }

    @GetMapping("/export-task/{id}")
    @Operation(summary = "查询租户异步导出任务")
    @PreAuthorize("@ss.hasPermission('system:tenant:export')")
    public CommonResult<TenantExportTaskVO> getExportTask(@PathVariable("id") String id) {
        return success(tenantExportTaskService.get(id));
    }

    @GetMapping("/export-task/{id}/download")
    @Operation(summary = "下载租户异步导出任务结果")
    @PreAuthorize("@ss.hasPermission('system:tenant:export')")
    public void downloadExportTask(@PathVariable("id") String id, HttpServletResponse response) throws IOException {
        byte[] bytes = tenantExportTaskService.download(id);
        if (bytes == null) {
            response.setStatus(404);
            return;
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=tenant-export.xlsx");
        response.getOutputStream().write(bytes);
    }

}
