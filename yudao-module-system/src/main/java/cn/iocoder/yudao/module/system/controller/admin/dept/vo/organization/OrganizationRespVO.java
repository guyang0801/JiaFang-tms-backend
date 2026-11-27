package cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 组织 Response VO")
@Data
@ExcelIgnoreUnannotated
public class OrganizationRespVO {

    @Schema(description = "组织编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("组织编号")
    private Long id;

    @Schema(description = "上级组织编号（根组织恒为 0）", example = "0")
    private Long parentId;

    @Schema(description = "组织名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "华东大区")
    @ExcelProperty("组织名称")
    private String name;

    @Schema(description = "组织编码（租户内唯一，软删后不回收）", example = "ORG-001")
    @ExcelProperty("组织编码")
    private String code;

    @Schema(description = "同级展示顺序", example = "1")
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "层级深度（根组织=0，不落库，父链计算）", example = "1")
    @ExcelProperty("层级深度")
    private Integer depth;

    @Schema(description = "状态（前端口径：1 启用 / 2 停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "负责人（文本）", example = "张三")
    @ExcelProperty("负责人")
    private String leader;

    @Schema(description = "备注", example = "华东区域总部")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "上级路径（根到当前节点的完整名称链，导出用）", example = "天枢集团/华东大区")
    @ExcelProperty("上级路径")
    private String parentPath;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
