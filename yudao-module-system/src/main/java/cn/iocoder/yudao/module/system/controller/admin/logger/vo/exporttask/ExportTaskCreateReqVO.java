package cn.iocoder.yudao.module.system.controller.admin.logger.vo.exporttask;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Schema(description = "管理后台 - 通用导出任务提交 Request VO")
@Data
public class ExportTaskCreateReqVO {

    @Schema(description = "来源模块标识：operate-log/login-log/export-log", requiredMode = Schema.RequiredMode.REQUIRED, example = "operate-log")
    @NotBlank(message = "来源模块不能为空")
    private String sourceModule;

    @Schema(description = "导出文件名", requiredMode = Schema.RequiredMode.REQUIRED, example = "操作日志.xlsx")
    @NotBlank(message = "文件名不能为空")
    private String fileName;

    @Schema(description = "提交时筛选条件快照（人话文案）", example = "操作模块：SYSTEM 角色")
    private String filterCondition;

    @Schema(description = "原生口径查询参数快照（后端按快照生成文件）")
    private Map<String, Object> params;

}
