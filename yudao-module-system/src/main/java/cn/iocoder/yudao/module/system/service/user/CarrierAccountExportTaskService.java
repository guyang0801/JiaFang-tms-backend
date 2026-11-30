package cn.iocoder.yudao.module.system.service.user;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountRespVO;
import cn.iocoder.yudao.module.system.service.common.ExportSpec;
import cn.iocoder.yudao.module.system.service.common.ExportTask;
import cn.iocoder.yudao.module.system.service.common.ExportTaskService;
import cn.iocoder.yudao.module.system.service.permission.PermissionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 承运商账号异步导出适配器：复用公共 ExportTaskService，ownerKey 复合租户 + 用户做双隔离。
 */
@Service
public class CarrierAccountExportTaskService {

    private static final String EXPORT_PERMISSION = "system:carrier-account:export";

    @Resource
    private CarrierAccountService carrierAccountService;
    @Resource
    private ExportTaskService exportTaskService;
    @Resource
    private PermissionService permissionService;

    public CarrierAccountExportTaskVO submit(CarrierAccountPageReqVO reqVO) {
        return BeanUtils.toBean(exportTaskService.submit(reqVO, buildSpec()), CarrierAccountExportTaskVO.class);
    }

    public CarrierAccountExportTaskVO get(String id) {
        return BeanUtils.toBean(exportTaskService.get(id, buildSpec()), CarrierAccountExportTaskVO.class);
    }

    public byte[] download(String id) {
        return exportTaskService.download(id, buildSpec());
    }

    private ExportSpec<CarrierAccountPageReqVO, CarrierAccountRespVO> buildSpec() {
        return ExportSpec.<CarrierAccountPageReqVO, CarrierAccountRespVO>builder()
                .fileName("承运商账号列表.xlsx")
                .sheetName("承运商账号")
                .head(CarrierAccountRespVO.class)
                .fetcher(req -> {
                    CarrierAccountPageReqVO exportReq = BeanUtils.toBean(req, CarrierAccountPageReqVO.class);
                    exportReq.setPageNo(1);
                    exportReq.setPageSize(PageParam.PAGE_SIZE_NONE);
                    List<CarrierAccountRespVO> list = carrierAccountService.getCarrierAccountPage(exportReq).getList();
                    AtomicInteger index = new AtomicInteger(1);
                    list.forEach(vo -> vo.setIndex(index.getAndIncrement()));
                    return list;
                })
                .downloadUrlPrefix("/system/carrier-account/export-task")
                .ownerKey(currentOwnerKey())
                // 提交门禁：租户上下文缺失直接拒绝，杜绝无租户范围查询
                .submitGuard(req -> TenantContextHolder.getTenantId() != null && hasExportPermission())
                // 读取门禁：按当前租户取任务，并校验 ownerKey 租户段与用户段
                .readGuard(this::canRead)
                .build();
    }

    private boolean hasExportPermission() {
        Long userId = getLoginUserId();
        return userId != null && permissionService.hasAnyPermissions(userId, EXPORT_PERMISSION);
    }

    private boolean canRead(String taskId) {
        if (TenantContextHolder.getTenantId() == null || !hasExportPermission()) {
            return false;
        }
        ExportTask task = exportTaskService.getAuditTask(taskId); // 已按当前租户过滤
        return task != null && Objects.equals(task.getOwnerKey(), currentOwnerKey());
    }

    private static String currentOwnerKey() {
        return "t" + TenantContextHolder.getTenantId() + ":u" + getLoginUserId();
    }

}
