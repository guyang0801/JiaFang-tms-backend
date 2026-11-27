package cn.iocoder.yudao.module.system.controller.admin.notify.vo.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 站内信高级搜索结构化条件（与 PostQueryConditionVO 同构；字段白名单由 NotifyMessageMapper 声明）。
 */
@Data
@Schema(description = "管理后台 - 站内信高级搜索条件")
public class NotifyMessageQueryConditionVO {

    @Schema(description = "字段名（消息记录白名单：userId/userType/templateCode/templateType/createTime；我的站内信白名单：templateCode/createTime）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String field;

    @Schema(description = "操作符：eq/ne/like/notLike/startsWith/endsWith/gt/gte/lt/lte/between/in/notIn/isNull/isNotNull", requiredMode = Schema.RequiredMode.REQUIRED)
    private String op;

    @Schema(description = "值（between 为起始值）")
    private Object value;

    @Schema(description = "第二值（between 为结束值）")
    private Object value2;

}
