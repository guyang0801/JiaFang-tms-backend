package cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant;

import cn.iocoder.yudao.module.system.service.common.ImportResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 租户导入结果 VO
 */
@Schema(description = "管理后台 - 租户导入结果 VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantImportRespVO {

    @Schema(description = "成功行数", example = "12")
    private Integer successCount;

    @Schema(description = "跳过行数", example = "1")
    private Integer skipCount;

    @Schema(description = "失败行明细")
    private List<ImportResult.FailureRow> failureRows;

}
