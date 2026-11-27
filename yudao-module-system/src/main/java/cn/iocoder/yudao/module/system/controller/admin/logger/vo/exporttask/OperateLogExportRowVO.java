package cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelProperty;

/**
 * 操作日志导出行（审计口径；文本字段提交侧集中脱敏）
 */
@Data
@Schema(description = "管理后台 - 操作日志导出行")
public class OperateLogExportRowVO {

    @Schema(description = "日志编号")
    @ExcelProperty("日志编号")
    private String id;

    @Schema(description = "操作人")
    @ExcelProperty("操作人")
    private String userName;

    @Schema(description = "操作模块")
    @ExcelProperty("操作模块")
    private String type;

    @Schema(description = "操作名")
    @ExcelProperty("操作名")
    private String subType;

    @Schema(description = "操作内容")
    @ExcelProperty("操作内容")
    private String action;

    @Schema(description = "业务编号")
    @ExcelProperty("业务编号")
    private String bizId;

    @Schema(description = "操作时间")
    @ExcelProperty("操作时间")
    private String createTime;

    @Schema(description = "操作 IP")
    @ExcelProperty("操作 IP")
    private String userIp;

}
