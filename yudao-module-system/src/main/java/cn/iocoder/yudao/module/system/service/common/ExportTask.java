package cn.iocoder.yudao.module.system.service.common;

import lombok.Data;

/**
 * 异步导出任务（公共能力内部模型）
 */
@Data
public class ExportTask {

    private String id;
    private String status;
    private String fileName;
    private String summary;
    private byte[] bytes;
    /** 提交人标识（登录用户）；下载时由公共服务做归属校验 */
    private String ownerKey;

}
