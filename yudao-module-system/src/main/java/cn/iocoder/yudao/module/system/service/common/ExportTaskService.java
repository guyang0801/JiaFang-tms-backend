package cn.iocoder.yudao.module.system.service.common;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import jakarta.annotation.Resource;
import org.apache.fesod.sheet.FesodSheet;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * 异步导出任务服务（后端公共能力）
 *
 * 只负责任务机制与 Excel 写出；菜单语义、权限、任务归属由 ExportSpec 传入。
 */
@Service
public class ExportTaskService {

    @Resource
    private ExportTaskStore exportTaskStore;

    public <TReq, TResp> ExportTaskVO submit(TReq reqVO, ExportSpec<TReq, TResp> spec) {
        if (spec.getSubmitGuard() != null && !spec.getSubmitGuard().test(reqVO)) {
            throw new IllegalArgumentException("无导出权限");
        }
        String id = UUID.randomUUID().toString().replace("-", "");
        ExportTask task = new ExportTask();
        task.setId(id);
        task.setStatus("处理中");
        task.setFileName(spec.getFileName());
        task.setSummary("生成中…");
        task.setOwnerKey(spec.getOwnerKey());
        // 审计快照（DEC-LOG-003）：提交时一次性落 store，禁查询时逐行翻译
        task.setTenantId(TenantContextHolder.getTenantId());
        task.setCreateTime(LocalDateTime.now());
        task.setSourceModule(spec.getSourceModule());
        task.setFilterCondition(spec.getFilterCondition());
        task.setMasked(spec.getMasked());
        task.setExporterName(spec.getExporterName());
        exportTaskStore.put(task);

        // 异步线程丢失请求上下文：提交时捕获租户编号，执行时显式带上下文（租户隔离查询必需）
        Long tenantId = TenantContextHolder.getTenantId();
        CompletableFuture.runAsync(() -> {
            try {
                byte[] bytes = TenantUtils.execute(tenantId, () -> {
                    List<TResp> list = spec.getFetcher().apply(reqVO);
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    FesodSheet.write(out, spec.getHead())
                            .sheet(spec.getSheetName())
                            .doWrite(list);
                    task.setExportCount(list.size());
                    return out.toByteArray();
                });
                task.setBytes(bytes);
                task.setStatus("成功");
                task.setSummary("生成完成，可下载 .xlsx");
            } catch (Exception ex) {
                task.setStatus("失败");
                task.setSummary("导出失败：" + ex.getMessage());
                task.setFailReason(ex.getMessage());
            } finally {
                task.setFinishTime(LocalDateTime.now());
            }
        });
        return toVO(task, spec);
    }

    public ExportTaskVO get(String id, ExportSpec<?, ?> spec) {
        ExportTask task = readableTask(id, spec);
        return task == null ? null : toVO(task, spec);
    }

    public byte[] download(String id, ExportSpec<?, ?> spec) {
        ExportTask task = readableTask(id, spec);
        return task == null ? null : task.getBytes();
    }

    /**
     * 审计取证口径取任务（DEC-LOG-003）：不校验 ownerKey（审计视图跨提交人可读，权限由菜单权限串收口），
     * 但必须按当前租户过滤，防止内存 store 跨租户串数据。
     */
    public ExportTask getAuditTask(String id) {
        ExportTask task = exportTaskStore.get(id);
        if (task == null) {
            return null;
        }
        return Objects.equals(task.getTenantId(), TenantContextHolder.getTenantId()) ? task : null;
    }

    /**
     * 审计取证口径下载文件
     */
    public byte[] downloadAudit(String id) {
        ExportTask task = getAuditTask(id);
        return task == null ? null : task.getBytes();
    }

    /**
     * 当前租户的任务快照（审计分页用，过滤在调用方完成）
     */
    public List<ExportTask> listCurrentTenantTasks() {
        Long tenantId = TenantContextHolder.getTenantId();
        return exportTaskStore.list().stream()
                .filter(task -> Objects.equals(task.getTenantId(), tenantId))
                .collect(java.util.stream.Collectors.toList());
    }

    private ExportTask readableTask(String id, ExportSpec<?, ?> spec) {
        if (spec.getReadGuard() != null && !spec.getReadGuard().test(id)) {
            throw new IllegalArgumentException("无任务访问权限");
        }
        ExportTask task = exportTaskStore.get(id);
        if (task != null && spec.getOwnerKey() != null && !Objects.equals(task.getOwnerKey(), spec.getOwnerKey())) {
            throw new IllegalArgumentException("无任务访问权限");
        }
        return task;
    }

    private static ExportTaskVO toVO(ExportTask task, ExportSpec<?, ?> spec) {
        ExportTaskVO vo = BeanUtils.toBean(task, ExportTaskVO.class);
        if ("成功".equals(task.getStatus())) {
            vo.setDownloadUrl(spec.getDownloadUrlPrefix() + "/" + task.getId() + "/download");
        }
        return vo;
    }

}
