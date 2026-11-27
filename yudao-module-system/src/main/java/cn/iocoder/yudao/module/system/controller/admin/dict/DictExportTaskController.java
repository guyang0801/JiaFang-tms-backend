package cn.iocoder.yudao.module.system.controller.admin.dict;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.DictExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.type.DictTypePageReqVO;
import cn.iocoder.yudao.module.system.service.dict.DictExportTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 字典异步导出任务（DEC-DICT-006，契约 exportTask/exportTaskGet/exportTaskDownload 三件套）
 *
 * 页面级命名空间 /system/dict/export-task*：导出内容为类型 + 键值合并清单，
 * 不归属 dict-type / dict-data 单表导出（原生 /export-excel 保留不动）。
 */
@Tag(name = "管理后台 - 字典异步导出任务")
@RestController
@RequestMapping("/system/dict")
@Validated
public class DictExportTaskController {

    @Resource
    private DictExportTaskService dictExportTaskService;

    @PostMapping("/export-task")
    @Operation(summary = "提交字典异步导出任务")
    @PreAuthorize("@ss.hasPermission('system:dict:export')")
    public CommonResult<DictExportTaskVO> createExportTask(@Valid @RequestBody DictTypePageReqVO reqVO) {
        return success(dictExportTaskService.submit(reqVO));
    }

    @GetMapping("/export-task/{id}")
    @Operation(summary = "查询字典异步导出任务")
    @PreAuthorize("@ss.hasPermission('system:dict:export')")
    public CommonResult<DictExportTaskVO> getExportTask(@PathVariable("id") String id) {
        return success(dictExportTaskService.get(id));
    }

    @GetMapping("/export-task/{id}/download")
    @Operation(summary = "下载字典异步导出任务结果")
    @PreAuthorize("@ss.hasPermission('system:dict:export')")
    public void downloadExportTask(@PathVariable("id") String id, HttpServletResponse response) throws IOException {
        byte[] bytes = dictExportTaskService.download(id);
        if (bytes == null) {
            response.setStatus(404);
            return;
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=dict-export.xlsx");
        response.getOutputStream().write(bytes);
    }

}
