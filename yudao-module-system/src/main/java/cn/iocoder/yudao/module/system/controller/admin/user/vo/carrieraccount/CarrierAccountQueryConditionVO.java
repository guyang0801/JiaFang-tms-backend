package cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "管理后台 - 承运商账号高级搜索条件")
public class CarrierAccountQueryConditionVO {

    @Schema(description = "字段名（白名单：username/nickname/mobile/carrierName/status/expireTime/createTime/lockStatus）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String field;

    @Schema(description = "操作：eq/ne/like/notLike/startsWith/endsWith/gt/gte/lt/lte/between/in/notIn/isNull/isNotNull", requiredMode = Schema.RequiredMode.REQUIRED)
    private String op;

    @Schema(description = "值（between 为起始值）")
    private Object value;

    @Schema(description = "第二值（between 为结束值）")
    private Object value2;

}
