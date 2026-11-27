package cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通用导出任务审计行 RespVO
 *
 * 字段名对齐 S3 冻结前端契约（taskStatus 命名与 mock 一致），由 Controller 从公共 ExportTask 转换。
 */
@Schema(description = "管理后台 - 通用导出任务审计行 Response VO")
@Data
public class ExportTaskRespVO {

    @Schema(description = "任务编号")
    private String id;

    @Schema(description = "导出人昵称快照")
    private String exporterName;

    @Schema(description = "来源模块")
    private String sourceModule;

    @Schema(description = "筛选条件快照")
    private String filterCondition;

    @Schema(description = "导出条数")
    private Integer exportCount;

    @Schema(description = "任务状态：处理中/成功/失败")
    private String taskStatus;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "人话文案（与 failReason 并存）")
    private String summary;

    @Schema(description = "是否已脱敏")
    private Boolean masked;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "提交时间")
    private LocalDateTime createTime;

    @Schema(description = "完成时间")
    private LocalDateTime finishTime;

}
