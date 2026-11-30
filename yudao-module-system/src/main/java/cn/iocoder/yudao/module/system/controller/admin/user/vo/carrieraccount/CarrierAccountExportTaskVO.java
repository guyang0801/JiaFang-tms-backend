package cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "管理后台 - 承运商账号异步导出任务")
public class CarrierAccountExportTaskVO {

    @Schema(description = "任务编号")
    private String id;

    @Schema(description = "状态：处理中/成功/失败")
    private String status;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "结果说明")
    private String summary;

    @Schema(description = "下载地址")
    private String downloadUrl;

}
