package cn.iocoder.yudao.module.system.controller.admin.user;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountRespVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.user.UserUpdateStatusReqVO;
import cn.iocoder.yudao.module.system.service.user.CarrierAccountExportTaskService;
import cn.iocoder.yudao.module.system.service.user.CarrierAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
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

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 承运商账号管理（MOD-009）：契约端点见 contract-carrier-account.yaml；
 * 恒定过滤 account_type=2 由专用 Service/Mapper 兜底，前端传值不可信。
 */
@Tag(name = "管理后台 - 承运商账号")
@RestController
@RequestMapping("/system/carrier-account")
@Validated
public class CarrierAccountController {

    @Resource
    private CarrierAccountService carrierAccountService;
    @Resource
    private CarrierAccountExportTaskService carrierAccountExportTaskService;

    @GetMapping("/page")
    @Operation(summary = "获得承运商账号分页列表")
    @PreAuthorize("@ss.hasPermission('system:carrier-account:query')")
    public CommonResult<PageResult<CarrierAccountRespVO>> getCarrierAccountPage(@Valid CarrierAccountPageReqVO reqVO) {
        return success(carrierAccountService.getCarrierAccountPage(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得承运商账号详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:carrier-account:query')")
    public CommonResult<CarrierAccountRespVO> getCarrierAccount(@RequestParam("id") Long id) {
        return success(carrierAccountService.getCarrierAccount(id));
    }

    @PostMapping("/create")
    @Operation(summary = "新增承运商账号")
    @PreAuthorize("@ss.hasPermission('system:carrier-account:create')")
    @ApiAccessLog(sanitizeKeys = {"password"})
    public CommonResult<Long> createCarrierAccount(@Valid @RequestBody CarrierAccountSaveReqVO reqVO) {
        return success(carrierAccountService.createCarrierAccount(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "修改承运商账号")
    @PreAuthorize("@ss.hasPermission('system:carrier-account:update')")
    @ApiAccessLog(sanitizeKeys = {"password"})
    public CommonResult<Boolean> updateCarrierAccount(@Valid @RequestBody CarrierAccountSaveReqVO reqVO) {
        carrierAccountService.updateCarrierAccount(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除承运商账号")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:carrier-account:delete')")
    @ApiAccessLog
    public CommonResult<Boolean> deleteCarrierAccount(@RequestParam("id") Long id) {
        carrierAccountService.deleteCarrierAccount(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除承运商账号（整批原子）")
    @Parameter(name = "ids", description = "编号列表，逗号分隔", required = true)
    @PreAuthorize("@ss.hasPermission('system:carrier-account:delete')")
    @ApiAccessLog
    public CommonResult<Boolean> deleteCarrierAccountList(@RequestParam("ids") @NotEmpty List<Long> ids) {
        carrierAccountService.deleteCarrierAccountList(ids);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "修改承运商账号状态")
    @PreAuthorize("@ss.hasPermission('system:carrier-account:update')")
    @ApiAccessLog
    public CommonResult<Boolean> updateCarrierAccountStatus(@Valid @RequestBody UserUpdateStatusReqVO reqVO) {
        carrierAccountService.updateCarrierAccountStatus(reqVO.getId(), reqVO.getStatus());
        return success(true);
    }

    @PutMapping("/reset-password")
    @Operation(summary = "重置承运商账号密码为全局初始密码（明文不出后端）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:carrier-account:update')")
    @ApiAccessLog(requestEnable = false)
    public CommonResult<Boolean> resetCarrierAccountPassword(@RequestParam("id") Long id) {
        carrierAccountService.resetCarrierAccountPassword(id);
        return success(true);
    }

    @PostMapping("/export-task")
    @Operation(summary = "提交承运商账号异步导出任务")
    @PreAuthorize("@ss.hasPermission('system:carrier-account:export')")
    public CommonResult<CarrierAccountExportTaskVO> createExportTask(@Valid @RequestBody CarrierAccountPageReqVO reqVO) {
        return success(carrierAccountExportTaskService.submit(reqVO));
    }

    @GetMapping("/export-task/{id}")
    @Operation(summary = "查询承运商账号异步导出任务")
    @PreAuthorize("@ss.hasPermission('system:carrier-account:export')")
    public CommonResult<CarrierAccountExportTaskVO> getExportTask(@PathVariable("id") String id) {
        return success(carrierAccountExportTaskService.get(id));
    }

    @GetMapping("/export-task/{id}/download")
    @Operation(summary = "下载承运商账号异步导出任务结果")
    @PreAuthorize("@ss.hasPermission('system:carrier-account:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void downloadExportTask(@PathVariable("id") String id, HttpServletResponse response) throws IOException {
        byte[] bytes = carrierAccountExportTaskService.download(id);
        if (bytes == null) {
            response.setStatus(404);
            return;
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=carrier-account-export.xlsx");
        response.getOutputStream().write(bytes);
    }

}
