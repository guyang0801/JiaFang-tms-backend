package cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount;

import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
import cn.iocoder.yudao.module.system.enums.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.time.LocalDateTime;
import java.util.Set;

@Schema(description = "管理后台 - 承运商账号 Response VO（列表/详情/导出同口径）")
@Data
@ExcelIgnoreUnannotated
public class CarrierAccountRespVO {

    @Schema(description = "序号（仅导出赋值）", example = "1")
    @ExcelProperty("序号")
    private Integer index;

    @Schema(description = "账号编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "carrier_01")
    @ExcelProperty("账号")
    private String username;

    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("姓名")
    private String nickname;

    @Schema(description = "手机号", requiredMode = Schema.RequiredMode.REQUIRED, example = "15601691300")
    @ExcelProperty("手机号")
    private String mobile;

    @Schema(description = "承运商名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "禾丰物流")
    @ExcelProperty("承运商名称")
    private String carrierName;

    @Schema(description = "角色编号数组")
    private Set<Long> roleIds;

    @Schema(description = "角色名称（导出/列表展示）")
    @ExcelProperty("角色")
    private String roleNames;

    @Schema(description = "状态：0=启用 1=停用", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;

    @Schema(description = "到期时间，NULL 表示长期", example = "2099-12-31 23:59:59")
    @ExcelProperty("到期日")
    private LocalDateTime expireTime;

    @Schema(description = "锁定状态：0=正常 1=已锁定", example = "0")
    @ExcelProperty("锁定状态")
    private Integer lockStatus;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "操作人（经 UserDisplayUtils 翻译昵称）", example = "管理员")
    @ExcelProperty("操作人")
    private String creator;

}
