package cn.iocoder.yudao.module.system.service.common;

import lombok.Data;

/**
 * 异步导出任务对外 VO（公共能力）
 */
@Data
public class ExportTaskVO {

    private String id;
    private String status;
    private String fileName;
    private String summary;
    private String downloadUrl;

}
