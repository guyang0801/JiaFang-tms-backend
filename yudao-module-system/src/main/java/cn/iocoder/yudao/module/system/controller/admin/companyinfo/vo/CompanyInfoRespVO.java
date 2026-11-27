package cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 企业信息 Response VO")
@Data
public class CompanyInfoRespVO {

    @Schema(description = "企业档案编号", example = "1")
    private Long id;

    @Schema(description = "企业名称", example = "佳禾物流集团")
    private String name;

    @Schema(description = "企业编码", example = "JHQY-001")
    private String code;

    @Schema(description = "企业简称", example = "佳禾物流")
    private String shortName;

    @Schema(description = "统一社会信用代码", example = "91330100MA2XXXXX0X")
    private String creditCode;

    @Schema(description = "法定代表人", example = "张三")
    private String legalPerson;

    @Schema(description = "所在省市区（行政区划 area_id）", example = "330100")
    private Long areaId;

    @Schema(description = "详细地址", example = "杭州市西湖区某某路 1 号")
    private String address;

    @Schema(description = "联系人", example = "李四")
    private String contactName;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    @Schema(description = "联系邮箱", example = "contact@jiahe.com")
    private String contactEmail;

    @Schema(description = "企业 logo URL")
    private String logoUrl;

    @Schema(description = "营业执照附件 URL")
    private String licenseUrl;

    @Schema(description = "企业简介")
    private String introduction;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "更新人昵称（经 AdminUserApi 批量映射，backend.user.lookup 复用）", example = "芋道")
    private String updaterName;

}
