package cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 企业信息高级搜索结构化条件（与 DictQueryConditionVO/PostQueryConditionVO 同构；字段白名单由 CompanyInfoMapper 声明）
 */
@Schema(description = "管理后台 - 企业信息高级搜索条件 VO")
@Data
public class CompanyInfoQueryConditionVO {

    @Schema(description = "字段名，白名单：name/code/shortName/creditCode/contactName/contactPhone/updateTime/updaterName", example = "name")
    private String field;

    @Schema(description = "操作符，见 QueryConditionResolver 支持的算子", example = "like")
    private String op;

    @Schema(description = "条件值")
    private Object value;

    @Schema(description = "范围条件的第二值（between）")
    private Object value2;

}
