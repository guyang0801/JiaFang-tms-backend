package cn.iocoder.yudao.module.system.service.common;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 导出任务内存存储（S5 交付；后续由持久化实现替换）
 */
@Service
public class InMemoryExportTaskStore implements ExportTaskStore {

    private final Map<String, ExportTask> tasks = new ConcurrentHashMap<>();

    @Override
    public void put(ExportTask task) {
        tasks.put(task.getId(), task);
    }

    @Override
    public ExportTask get(String id) {
        return tasks.get(id);
    }

}
