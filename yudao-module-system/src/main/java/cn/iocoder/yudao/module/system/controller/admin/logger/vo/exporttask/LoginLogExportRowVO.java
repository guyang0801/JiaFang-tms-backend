package cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelProperty;

/**
 * 登录日志导出行（审计口径；文本字段提交侧集中脱敏）
 */
@Data
@Schema(description = "管理后台 - 登录日志导出行")
public class LoginLogExportRowVO {

    @Schema(description = "日志编号")
    @ExcelProperty("日志编号")
    private String id;

    @Schema(description = "日志类型：登录/登出/登录失败")
    @ExcelProperty("日志类型")
    private String logType;

    @Schema(description = "用户账号")
    @ExcelProperty("用户账号")
    private String username;

    @Schema(description = "登录结果：成功/失败")
    @ExcelProperty("登录结果")
    private String result;

    @Schema(description = "登录 IP")
    @ExcelProperty("登录 IP")
    private String userIp;

    @Schema(description = "登录时间")
    @ExcelProperty("登录时间")
    private String createTime;

}
