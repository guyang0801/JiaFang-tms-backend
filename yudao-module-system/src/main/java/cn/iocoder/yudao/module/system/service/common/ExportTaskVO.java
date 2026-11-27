package cn.iocoder.yudao.module.system.service.common;

import lombok.Data;

import java.time.LocalDateTime;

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

    // ======================= 审计字段（DEC-LOG-003 泛化） =======================

    private Long tenantId;
    private String exporterName;
    private String sourceModule;
    private String filterCondition;
    private Integer exportCount;
    private Boolean masked;
    private LocalDateTime createTime;
    private LocalDateTime finishTime;
    private String failReason;

}
