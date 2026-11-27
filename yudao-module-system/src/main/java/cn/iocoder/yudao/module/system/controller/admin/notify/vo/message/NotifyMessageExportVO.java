package cn.iocoder.yudao.module.system.controller.admin.notify.vo.message;

import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
import cn.iocoder.yudao.module.system.enums.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.time.LocalDateTime;

/**
 * 站内信消息 Excel 导出 VO（列对齐契约 in_list：编号/用户编号/用户类型/模板编码/发送人名称/消息内容/模板类型/是否已读/阅读时间/发送时间）。
 */
@Schema(description = "管理后台 - 站内信消息 Excel 导出 Response VO")
@Data
@ExcelIgnoreUnannotated
public class NotifyMessageExportVO {

    @Schema(description = "编号")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "用户编号")
    @ExcelProperty("用户编号")
    private Long userId;

    @Schema(description = "用户类型，参见 UserTypeEnum 枚举")
    @ExcelProperty(value = "用户类型", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.USER_TYPE)
    private Integer userType;

    @Schema(description = "模板编码")
    @ExcelProperty("模板编码")
    private String templateCode;

    @Schema(description = "发送人名称")
    @ExcelProperty("发送人名称")
    private String templateNickname;

    @Schema(description = "消息内容")
    @ExcelProperty("消息内容")
    private String templateContent;

    @Schema(description = "模板类型，对应 system_notify_template_type 字典")
    @ExcelProperty(value = "模板类型", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.NOTIFY_TEMPLATE_TYPE)
    private Integer templateType;

    @Schema(description = "是否已读（已读/未读）")
    @ExcelProperty("是否已读")
    private String readStatus;

    @Schema(description = "阅读时间")
    @ExcelProperty("阅读时间")
    private LocalDateTime readTime;

    @Schema(description = "发送时间")
    @ExcelProperty("发送时间")
    private LocalDateTime createTime;

}
