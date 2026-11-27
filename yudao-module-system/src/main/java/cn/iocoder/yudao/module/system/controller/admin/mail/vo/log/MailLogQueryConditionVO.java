package cn.iocoder.yudao.module.system.controller.admin.mail.vo.log;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 邮箱日志高级搜索结构化条件（与 PostQueryConditionVO 同构；字段白名单由 MailLogMapper 声明）。
 */
@Data
@Schema(description = "管理后台 - 邮箱日志高级搜索条件")
public class MailLogQueryConditionVO {

    @Schema(description = "字段名（白名单：toMails/templateTitle/sendStatus/sendTime/createTime）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String field;

    @Schema(description = "操作符：eq/ne/like/notLike/startsWith/endsWith/gt/gte/lt/lte/between/in/notIn/isNull/isNotNull", requiredMode = Schema.RequiredMode.REQUIRED)
    private String op;

    @Schema(description = "值（between 为起始值）")
    private Object value;

    @Schema(description = "第二值（between 为结束值）")
    private Object value2;

}
