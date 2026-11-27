package cn.iocoder.yudao.module.system.controller.admin.dict.vo.type;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 字典高级搜索结构化条件（与 PostQueryConditionVO 同构；字段白名单由 DictTypeMapper 声明）
 */
@Schema(description = "管理后台 - 字典高级搜索条件 VO")
@Data
public class DictQueryConditionVO {

    @Schema(description = "字段名，白名单：name/type/status/createTime", example = "name")
    private String field;

    @Schema(description = "操作符，见 QueryConditionResolver 支持的算子", example = "eq")
    private String op;

    @Schema(description = "条件值")
    private Object value;

    @Schema(description = "范围条件的第二值（between）")
    private Object value2;

}
