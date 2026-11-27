package cn.iocoder.yudao.module.system.controller.admin.notify.vo.message;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 站内信重发 Request VO")
@Data
public class NotifyMessageResendReqVO {

    @Schema(description = "原站内信编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "站内信编号不能为空")
    private Long id;

}
