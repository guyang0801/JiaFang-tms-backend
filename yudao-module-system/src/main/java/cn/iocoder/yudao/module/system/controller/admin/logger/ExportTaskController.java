package cn.iocoder.yudao.module.system.controller.admin.logger;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask.ExportTaskCreateReqVO;
import cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask.ExportTaskPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask.ExportTaskRespVO;
import cn.iocoder.yudao.module.system.service.common.ExportTask;
import cn.iocoder.yudao.module.system.service.common.ExportTaskService;
import cn.iocoder.yudao.module.system.service.common.ExportTaskVO;
import cn.iocoder.yudao.module.system.service.logger.AuditExportTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.servlet.ServletUtils.writeAttachment;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 通用导出任务审计")
@RestController
@RequestMapping("/system/export-task")
@Validated
public class ExportTaskController {

    @Resource
    private ExportTaskService exportTaskService;
    @Resource
    private AuditExportTaskService auditExportTaskService;

    @GetMapping("/page")
    @Operation(summary = "导出任务审计分页列表（按当前租户过滤）")
    @PreAuthorize("@ss.hasPermission('system:operate-log:query')")
    public CommonResult<PageResult<ExportTaskRespVO>> pageExportTask(@Valid ExportTaskPageReqVO pageReqVO) {
        // 内存过滤分页（backend.page：禁为内存 store 造 DB 分页）；createTime 倒序
        List<ExportTask> tasks = new ArrayList<>(exportTaskService.listCurrentTenantTasks());
        tasks.removeIf(task -> !matchFilter(task, pageReqVO));
        tasks.sort(Comparator.comparing(ExportTask::getCreateTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return success(pageOf(pageReqVO, tasks));
    }

    @GetMapping("/get")
    @Operation(summary = "导出任务审计详情（审计取证口径，不校验提交人归属）")
    @Parameter(name = "id", description = "任务编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:operate-log:query')")
    public CommonResult<ExportTaskRespVO> getExportTask(@RequestParam("id") String id) {
        ExportTask task = exportTaskService.getAuditTask(id);
        return success(toRespVO(task));
    }

    @PostMapping("/create")
    @Operation(summary = "提交日志导出任务（导出行为本身落一条审计记录）")
    @PreAuthorize("@ss.hasPermission('system:operate-log:export')")
    public CommonResult<ExportTaskRespVO> createExportTask(@Valid @RequestBody ExportTaskCreateReqVO reqVO) {
        getLoginUserId(); // 未认证请求由安全层拦截；此处仅保持登录语义
        ExportTaskVO vo = auditExportTaskService.submit(reqVO);
        return success(toRespVO(exportTaskService.getAuditTask(vo.getId())));
    }

    @GetMapping("/download")
    @Operation(summary = "下载导出任务结果文件（审计取证口径，禁 .csv、禁同步导出）")
    @Parameter(name = "id", description = "任务编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:operate-log:export')")
    public void downloadExportTask(HttpServletResponse response, @RequestParam("id") String id) throws IOException {
        ExportTask task = exportTaskService.getAuditTask(id);
        if (task == null || task.getBytes() == null) {
            return;
        }
        String fileName = task.getFileName() == null ? "导出任务.xlsx" : task.getFileName();
        writeAttachment(response, fileName, task.getBytes());
    }

    private static boolean matchFilter(ExportTask task, ExportTaskPageReqVO reqVO) {
        if (reqVO.getExporterName() != null && !Objects.equals(task.getExporterName(), reqVO.getExporterName())) {
            return false;
        }
        if (reqVO.getSourceModule() != null && !Objects.equals(task.getSourceModule(), reqVO.getSourceModule())) {
            return false;
        }
        if (reqVO.getTaskStatus() != null && !Objects.equals(task.getStatus(), reqVO.getTaskStatus())) {
            return false;
        }
        if (reqVO.getCreateTime() != null && reqVO.getCreateTime().length == 2) {
            if (task.getCreateTime() == null
                    || task.getCreateTime().isBefore(reqVO.getCreateTime()[0])
                    || task.getCreateTime().isAfter(reqVO.getCreateTime()[1])) {
                return false;
            }
        }
        // keyword：多关键字逗号分词，命中导出人/来源模块/文件名任一列（与 TnSearch 语义对齐）
        if (reqVO.getKeyword() != null && !reqVO.getKeyword().isBlank()) {
            String haystack = (nullToEmpty(task.getExporterName()) + " "
                    + nullToEmpty(task.getSourceModule()) + " " + nullToEmpty(task.getFileName())).toLowerCase();
            for (String raw : reqVO.getKeyword().split("[,，]")) {
                String key = raw.trim().toLowerCase();
                if (key.isEmpty()) {
                    continue;
                }
                if (!haystack.contains(key)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static PageResult<ExportTaskRespVO> pageOf(ExportTaskPageReqVO pageReqVO, List<ExportTask> tasks) {
        int total = tasks.size();
        int fromIndex = Math.min((pageReqVO.getPageNo() - 1) * pageReqVO.getPageSize(), total);
        int toIndex = Math.min(fromIndex + pageReqVO.getPageSize(), total);
        List<ExportTaskRespVO> records = tasks.subList(fromIndex, toIndex).stream()
                .map(ExportTaskController::toRespVO)
                .toList();
        return new PageResult<>(records, (long) total);
    }

    private static ExportTaskRespVO toRespVO(ExportTask task) {
        if (task == null) {
            return null;
        }
        ExportTaskRespVO vo = new ExportTaskRespVO();
        vo.setId(task.getId());
        vo.setExporterName(task.getExporterName());
        vo.setSourceModule(task.getSourceModule());
        vo.setFilterCondition(task.getFilterCondition());
        vo.setExportCount(task.getExportCount());
        vo.setTaskStatus(task.getStatus());
        vo.setFileName(task.getFileName());
        vo.setSummary(task.getSummary());
        vo.setMasked(task.getMasked());
        vo.setFailReason(task.getFailReason());
        vo.setCreateTime(task.getCreateTime());
        vo.setFinishTime(task.getFinishTime());
        return vo;
    }

    private static String nullToEmpty(String text) {
        return text == null ? "" : text;
    }

}
