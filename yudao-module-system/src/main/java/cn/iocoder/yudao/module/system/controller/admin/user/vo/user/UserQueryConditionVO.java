package cn.iocoder.yudao.module.system.controller.admin.user.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 高级搜索结构化条件：op 与前端 TN_QUERY_OPS 一一对应（与租户菜单 TenantQueryConditionVO 同源）。
 */
@Data
@Schema(description = "管理后台 - 用户高级搜索条件")
public class UserQueryConditionVO {

    @Schema(description = "字段名（白名单：username/nickname/mobile/status/expireTime/createTime）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String field;

    @Schema(description = "操作符：eq/ne/like/notLike/startsWith/endsWith/gt/gte/lt/lte/between/in/notIn/isNull/isNotNull", requiredMode = Schema.RequiredMode.REQUIRED)
    private String op;

    @Schema(description = "值（between 为起始值）")
    private Object value;

    @Schema(description = "第二值（between 为结束值）")
    private Object value2;

}
