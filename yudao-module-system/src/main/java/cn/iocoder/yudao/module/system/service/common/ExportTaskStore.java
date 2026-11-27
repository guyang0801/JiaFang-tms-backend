package cn.iocoder.yudao.module.system.service.common;

/**
 * 导出任务存储接口（后端公共能力）
 *
 * S5 交付内存实现；后续持久化实现按同一接口替换。
 */
public interface ExportTaskStore {

    void put(ExportTask task);

    ExportTask get(String id);

    /**
     * 全量任务快照副本（审计分页用；禁暴露内部 Map）
     */
    java.util.List<ExportTask> list();

}
