package cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 组织新增/修改 Request VO")
@Data
public class OrganizationSaveReqVO {

    @Schema(description = "组织编号（更新时必填）", example = "1")
    private Long id;

    @Schema(description = "上级组织编号（根组织恒为 0，不可变）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long parentId;

    @Schema(description = "组织名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "华东大区")
    private String name;

    @Schema(description = "组织编码（选填，租户内唯一）", example = "ORG-001")
    private String code;

    @Schema(description = "同级展示顺序（非负整数，默认 0）", example = "1")
    private Integer sort;

    @Schema(description = "状态（前端口径：1 启用 / 2 停用）", example = "1")
    private Integer status;

    @Schema(description = "负责人（文本，≤20 字）", example = "张三")
    private String leader;

    @Schema(description = "备注（≤200 字）", example = "华东区域总部")
    private String remark;

}
