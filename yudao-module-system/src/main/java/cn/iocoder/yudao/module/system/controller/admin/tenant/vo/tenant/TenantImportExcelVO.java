package cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.fesod.sheet.annotation.ExcelProperty;

/**
 * 租户导入 Excel VO
 */
@Schema(description = "管理后台 - 租户导入 Excel VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantImportExcelVO {

    @ExcelProperty("租户编码")
    private String code;

    @ExcelProperty("租户名称")
    private String name;

    @ExcelProperty("联系人")
    private String contactName;

    @ExcelProperty("联系手机")
    private String contactMobile;

    @ExcelProperty("租户套餐")
    private String packageName;

    @ExcelProperty("账号额度")
    private Integer accountCount;

    @ExcelProperty("过期时间")
    private String expireTime;

    @ExcelProperty("备注")
    private String remark;

}
