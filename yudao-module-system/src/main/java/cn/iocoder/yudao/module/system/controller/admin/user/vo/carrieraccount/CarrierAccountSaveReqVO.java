package cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.framework.common.validation.Mobile;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 承运商账号创建/修改 Request VO")
@Data
public class CarrierAccountSaveReqVO {

    @Schema(description = "账号编号（修改时必填）", example = "1024")
    private Long id;

    @Schema(description = "账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "carrier_01")
    @NotBlank(message = "账号不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9_.]{4,30}$", message = "账号由 4-30 位字母、数字、下划线或点组成")
    @Size(min = 4, max = 30, message = "账号长度为 4-30 个字符")
    private String username;

    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotBlank(message = "姓名不能为空")
    @Size(max = 30, message = "姓名长度不能超过 30 个字符")
    private String nickname;

    @Schema(description = "手机号", requiredMode = Schema.RequiredMode.REQUIRED, example = "15601691300")
    @NotBlank(message = "手机号不能为空")
    @Mobile
    private String mobile;

    @Schema(description = "承运商名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "禾丰物流")
    @NotBlank(message = "承运商名称不能为空")
    @Size(max = 64, message = "承运商名称长度不能超过 64 个字符")
    private String carrierName;

    @Schema(description = "角色编号数组（决定功能与数据范围）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "角色不能为空")
    private List<Long> roleIds;

    @Schema(description = "到期时间，空表示长期有效", example = "2099-12-31 23:59:59")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime expireTime;

    @Schema(description = "状态，参见 CommonStatusEnum：0=启用 1=停用", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    @InEnum(value = CommonStatusEnum.class, message = "状态必须是 {value}")
    private Integer status;

}
