package cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Schema(description = "管理后台 - 企业信息分页列表 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class CompanyInfoPageReqVO extends PageParam {

    @Schema(description = "多关键字（逗号分隔，跨企业名称/编码做 OR 匹配）", example = "佳禾,JHQY")
    private String keyword;

    @Schema(description = "高级搜索结构化条件，字段白名单：name/code/shortName/creditCode/contactName/contactPhone/updateTime/updaterName")
    private List<CompanyInfoQueryConditionVO> conditions;

}
