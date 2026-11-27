package cn.iocoder.yudao.module.system.controller.admin.permission.vo.role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 高级搜索结构化条件：op 与前端 TN_QUERY_OPS 一一对应（与用户菜单 UserQueryConditionVO 同源）。
 */
@Data
@Schema(description = "管理后台 - 角色高级搜索条件")
public class RoleQueryConditionVO {

    @Schema(description = "字段名（白名单：name/code/type/status/createTime）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String field;

    @Schema(description = "操作符：eq/ne/like/notLike/startsWith/endsWith/gt/gte/lt/lte/between/in/notIn/isNull/isNotNull", requiredMode = Schema.RequiredMode.REQUIRED)
    private String op;

    @Schema(description = "值（between 为起始值）")
    private Object value;

    @Schema(description = "第二值（between 为结束值）")
    private Object value2;

}
