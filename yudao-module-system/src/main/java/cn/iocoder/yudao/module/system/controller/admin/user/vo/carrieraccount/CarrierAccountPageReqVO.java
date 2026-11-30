package cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 承运商账号分页/导出 Request VO")
@Data
@NoArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class CarrierAccountPageReqVO extends PageParam {

    @Schema(description = "账号，模糊匹配", example = "carrier_01")
    private String username;

    @Schema(description = "姓名，模糊匹配", example = "张三")
    private String nickname;

    @Schema(description = "手机号，模糊匹配", example = "156")
    private String mobile;

    @Schema(description = "承运商名称，模糊匹配", example = "禾丰")
    private String carrierName;

    @Schema(description = "多关键字（逗号分隔，跨账号/姓名/手机 OR 匹配）", example = "carrier_01,张三")
    private String keyword;

    @Schema(description = "状态：0=启用 1=停用", example = "0")
    private Integer status;

    @Schema(description = "锁定状态：0=正常 1=已锁定", example = "0")
    private Integer lockStatus;

    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @Schema(description = "创建时间区间")
    private LocalDateTime[] createTime;

    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @Schema(description = "到期时间区间")
    private LocalDateTime[] expireTime;

    @Schema(description = "角色编号数组（多选=拥有任一角色）")
    private List<Long> roleIds;

    @Schema(description = "高级搜索结构化条件")
    private List<CarrierAccountQueryConditionVO> conditions;

}
