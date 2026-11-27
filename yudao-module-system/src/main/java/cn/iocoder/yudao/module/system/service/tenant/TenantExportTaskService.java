package cn.iocoder.yudao.module.system.service.tenant;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantRespVO;
import cn.iocoder.yudao.module.system.service.common.ExportSpec;
import cn.iocoder.yudao.module.system.service.common.ExportTaskService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 租户异步导出任务适配器：菜单语义交给公共 ExportTaskService，避免复制导出任务机制。
 */
@Service
public class TenantExportTaskService {

    @Resource
    private TenantService tenantService;

    @Resource
    private ExportTaskService exportTaskService;

    public TenantExportTaskVO submit(TenantPageReqVO reqVO) {
        return BeanUtils.toBean(exportTaskService.submit(reqVO, buildSpec()), TenantExportTaskVO.class);
    }

    public TenantExportTaskVO get(String id) {
        return BeanUtils.toBean(exportTaskService.get(id, buildSpec()), TenantExportTaskVO.class);
    }

    public byte[] download(String id) {
        return exportTaskService.download(id, buildSpec());
    }

    private ExportSpec<TenantPageReqVO, TenantRespVO> buildSpec() {
        return ExportSpec.<TenantPageReqVO, TenantRespVO>builder()
                .fileName("租户列表.xlsx")
                .sheetName("租户")
                .head(TenantRespVO.class)
                .fetcher(req -> {
                    TenantPageReqVO exportReq = BeanUtils.toBean(req, TenantPageReqVO.class);
                    exportReq.setPageNo(1);
                    exportReq.setPageSize(PageParam.PAGE_SIZE_NONE);
                    return BeanUtils.toBean(tenantService.getTenantPage(exportReq).getList(), TenantRespVO.class);
                })
                .downloadUrlPrefix("/system/tenant/export-task")
                .ownerKey(currentOwnerKey())
                .build();
    }

    private static String currentOwnerKey() {
        return String.valueOf(getLoginUserId());
    }

}
