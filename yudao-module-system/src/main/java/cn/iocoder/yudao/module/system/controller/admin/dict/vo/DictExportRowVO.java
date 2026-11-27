package cn.iocoder.yudao.module.system.controller.admin.dict.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelProperty;

/**
 * 字典导出行（类型 + 键值合并清单，同 mock 口径；开发设计-字典管理 §4）
 *
 * 左栏每个类型一行（标签/键值/排序/颜色样式留空），其下每个字典值一行；
 * 全部为字符串列，状态/颜色直接写展示文案，避免 DictFormat 依赖字典缓存。
 */
@Data
@Schema(description = "管理后台 - 字典导出行")
public class DictExportRowVO {

    @Schema(description = "字典编号")
    @ExcelProperty("字典编号")
    private String id;

    @Schema(description = "字典名称（类型行）")
    @ExcelProperty("字典名称")
    private String name;

    @Schema(description = "字典类型")
    @ExcelProperty("字典类型")
    private String type;

    @Schema(description = "状态文案：启用/停用")
    @ExcelProperty("状态")
    private String status;

    @Schema(description = "备注")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "字典标签（键值行）")
    @ExcelProperty("标签")
    private String label;

    @Schema(description = "字典键值（键值行）")
    @ExcelProperty("键值")
    private String value;

    @Schema(description = "排序（键值行）")
    @ExcelProperty("排序")
    private String sort;

    @Schema(description = "颜色样式（键值行）")
    @ExcelProperty("颜色样式")
    private String colorType;

}
