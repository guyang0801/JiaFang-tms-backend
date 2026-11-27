package cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelProperty;

/**
 * 导出审计导出行（导出任务流水再导出；导出行为本身也被审计，PRD §5 自检口径）
 */
@Data
@Schema(description = "管理后台 - 导出审计导出行")
public class ExportTaskExportRowVO {

    @Schema(description = "任务编号")
    @ExcelProperty("任务编号")
    private String id;

    @Schema(description = "导出人")
    @ExcelProperty("导出人")
    private String exporterName;

    @Schema(description = "来源模块")
    @ExcelProperty("来源模块")
    private String sourceModule;

    @Schema(description = "筛选条件")
    @ExcelProperty("筛选条件")
    private String filterCondition;

    @Schema(description = "导出条数")
    @ExcelProperty("导出条数")
    private String exportCount;

    @Schema(description = "任务状态")
    @ExcelProperty("任务状态")
    private String taskStatus;

    @Schema(description = "是否已脱敏")
    @ExcelProperty("是否已脱敏")
    private String masked;

    @Schema(description = "提交时间")
    @ExcelProperty("提交时间")
    private String createTime;

}
