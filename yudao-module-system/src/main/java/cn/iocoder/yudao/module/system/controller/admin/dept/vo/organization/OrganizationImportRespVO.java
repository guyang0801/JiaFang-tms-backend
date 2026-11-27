package cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization;

import cn.iocoder.yudao.module.system.service.common.ImportResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 组织导入结果 VO：按行校验，失败行单独拒绝并给出原因，不整批失败。
 */
@Schema(description = "管理后台 - 组织导入结果 VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationImportRespVO {

    @Schema(description = "成功行数", example = "16")
    private Integer successCount;

    @Schema(description = "失败行明细")
    private List<ImportResult.FailureRow> failureRows;

}
