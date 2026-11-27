package cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.fesod.sheet.annotation.ExcelProperty;

/**
 * 组织导入 Excel VO：7 列模板（父节点编码/组织名称/组织编码/排序/状态/负责人/备注），
 * 列顺序与前端 TnImportDrawer 模板一致，不可调整、不可增删。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationImportExcelVO {

    @ExcelProperty("父节点编码")
    private String parentCode;

    @ExcelProperty("组织名称")
    private String name;

    @ExcelProperty("组织编码")
    private String code;

    @ExcelProperty("排序")
    private Integer sort;

    @ExcelProperty("状态")
    private Integer status;

    @ExcelProperty("负责人")
    private String leader;

    @ExcelProperty("备注")
    private String remark;

}
