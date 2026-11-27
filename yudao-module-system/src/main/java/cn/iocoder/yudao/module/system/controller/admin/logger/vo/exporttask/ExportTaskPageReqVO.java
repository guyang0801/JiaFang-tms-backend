package cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 通用导出任务审计分页列表 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ExportTaskPageReqVO extends PageParam {

    @Schema(description = "导出人，精确匹配", example = "管理员01")
    private String exporterName;

    @Schema(description = "来源模块，精确匹配", example = "操作日志")
    private String sourceModule;

    @Schema(description = "任务状态，精确匹配：处理中/成功/失败", example = "成功")
    private String taskStatus;

    @Schema(description = "提交时间", example = "[2026-11-01 00:00:00,2026-11-27 23:59:59]")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    @Schema(description = "关键字，逗号分隔多关键字，命中导出人/来源模块/文件名任一列", example = "管理员,操作日志")
    private String keyword;

}
