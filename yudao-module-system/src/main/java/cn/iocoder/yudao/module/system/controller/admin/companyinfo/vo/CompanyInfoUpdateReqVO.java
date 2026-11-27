package cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新请求 VO：**不含 code 字段**——企业编码建后不可改（DEC-CI-003）的结构性保证
 */
@Schema(description = "管理后台 - 企业信息更新 Request VO")
@Data
public class CompanyInfoUpdateReqVO {

    @Schema(description = "企业档案编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "企业档案编号不能为空")
    private Long id;

    @Schema(description = "企业名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "佳禾物流集团")
    @NotBlank(message = "企业名称不能为空")
    @Size(max = 80, message = "企业名称长度不能超过80个字符")
    private String name;

    @Schema(description = "企业简称", example = "佳禾物流")
    @Size(max = 40, message = "企业简称长度不能超过40个字符")
    private String shortName;

    @Schema(description = "统一社会信用代码", example = "91330100MA2XXXXX0X")
    @Size(max = 18, message = "统一社会信用代码长度不能超过18个字符")
    private String creditCode;

    @Schema(description = "法定代表人", example = "张三")
    @Size(max = 30, message = "法定代表人长度不能超过30个字符")
    private String legalPerson;

    @Schema(description = "所在省市区（行政区划 area_id）", example = "330100")
    private Long areaId;

    @Schema(description = "详细地址", example = "杭州市西湖区某某路 1 号")
    @Size(max = 120, message = "详细地址长度不能超过120个字符")
    private String address;

    @Schema(description = "联系人", example = "李四")
    @Size(max = 20, message = "联系人长度不能超过20个字符")
    private String contactName;

    @Schema(description = "联系电话", example = "13800138000")
    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    private String contactPhone;

    @Schema(description = "联系邮箱", example = "contact@jiahe.com")
    @Size(max = 50, message = "联系邮箱长度不能超过50个字符")
    private String contactEmail;

    @Schema(description = "企业 logo URL")
    private String logoUrl;

    @Schema(description = "营业执照附件 URL")
    private String licenseUrl;

    @Schema(description = "企业简介")
    @Size(max = 500, message = "企业简介长度不能超过500个字符")
    private String introduction;

    @Schema(description = "备注")
    @Size(max = 200, message = "备注长度不能超过200个字符")
    private String remark;

}
