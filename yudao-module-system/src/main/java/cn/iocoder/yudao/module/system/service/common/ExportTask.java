package cn.iocoder.yudao.module.system.service.common;

import lombok.Data;

import java.time.LocalDateTime;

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

    // ======================= 审计字段（DEC-LOG-003 泛化，全可选，存量调用方行为不变） =======================

    /** 提交时捕获的租户编号：内存 store 进程级全局，审计查询按租户过滤防串数据 */
    private Long tenantId;
    /** 导出人昵称快照（提交时落，禁查询时逐行翻译） */
    private String exporterName;
    /** 来源模块标识（如 操作日志/登录日志/字典管理） */
    private String sourceModule;
    /** 提交时筛选条件快照（人话文案） */
    private String filterCondition;
    /** 导出条数（异步完成后回填） */
    private Integer exportCount;
    /** 是否已脱敏 */
    private Boolean masked;
    /** 提交时间 */
    private LocalDateTime createTime;
    /** 完成时间（异步完成后回填） */
    private LocalDateTime finishTime;
    /** 失败原因（异步失败时回填；与 summary 并存，summary 维持人话文案） */
    private String failReason;

}
