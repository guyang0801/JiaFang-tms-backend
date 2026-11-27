package cn.iocoder.yudao.module.system.service.common;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import jakarta.annotation.Resource;
import org.apache.fesod.sheet.FesodSheet;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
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
        exportTaskStore.put(task);

        // 异步线程丢失请求上下文：提交时捕获租户编号，执行时显式带上下文（租户隔离查询必需）
        Long tenantId = TenantContextHolder.getTenantId();
        CompletableFuture.runAsync(() -> {
            try {
                byte[] bytes = TenantUtils.execute(tenantId, () -> buildExcel(reqVO, spec));
                task.setBytes(bytes);
                task.setStatus("成功");
                task.setSummary("生成完成，可下载 .xlsx");
            } catch (Exception ex) {
                task.setStatus("失败");
                task.setSummary("导出失败：" + ex.getMessage());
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

    private ExportTask readableTask(String id, ExportSpec<?, ?> spec) {
        if (spec.getReadGuard() != null && !spec.getReadGuard().test(id)) {
            throw new IllegalArgumentException("无任务访问权限");
        }
        ExportTask task = exportTaskStore.get(id);
        if (task != null && spec.getOwnerKey() != null && !java.util.Objects.equals(task.getOwnerKey(), spec.getOwnerKey())) {
            throw new IllegalArgumentException("无任务访问权限");
        }
        return task;
    }

    private <TReq, TResp> byte[] buildExcel(TReq reqVO, ExportSpec<TReq, TResp> spec) throws Exception {
        var list = spec.getFetcher().apply(reqVO);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        FesodSheet.write(out, spec.getHead())
                .sheet(spec.getSheetName())
                .doWrite(list);
        return out.toByteArray();
    }

    private static ExportTaskVO toVO(ExportTask task, ExportSpec<?, ?> spec) {
        ExportTaskVO vo = BeanUtils.toBean(task, ExportTaskVO.class);
        if ("成功".equals(task.getStatus())) {
            vo.setDownloadUrl(spec.getDownloadUrlPrefix() + "/" + task.getId() + "/download");
        }
        return vo;
    }

}
