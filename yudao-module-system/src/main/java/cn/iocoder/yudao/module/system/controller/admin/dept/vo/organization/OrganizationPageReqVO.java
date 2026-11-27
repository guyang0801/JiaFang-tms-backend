package cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

@Schema(description = "管理后台 - 组织分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OrganizationPageReqVO extends PageParam {

    @Schema(description = "多关键字（逗号分隔，跨组织名称/编码做 OR 匹配）", example = "华东,ORG-001")
    private String keyword;

    @Schema(description = "左树选中的导航节点：传入后仅返回该节点子树范围数据", example = "1")
    private Long parentScopeId;

    @Schema(description = "高级搜索结构化条件")
    private List<OrganizationQueryConditionVO> conditions;

}
