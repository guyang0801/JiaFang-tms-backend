package cn.iocoder.yudao.module.system.service.dept;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationRespVO;
import cn.iocoder.yudao.module.system.service.common.ExportSpec;
import cn.iocoder.yudao.module.system.service.common.ExportTaskService;
import cn.iocoder.yudao.module.system.service.common.ExportTaskVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 组织异步导出任务适配器：菜单语义交给公共 ExportTaskService，避免复制导出任务机制。
 * 空数据由 fetcher 返回空列表，公共件照常生成仅含表头的空模板（D-ORG-06）。
 */
@Service
public class OrganizationExportTaskService {

    @Resource
    private OrganizationService organizationService;

    @Resource
    private ExportTaskService exportTaskService;

    public ExportTaskVO submit(OrganizationPageReqVO reqVO) {
        return exportTaskService.submit(reqVO, buildSpec());
    }

    public ExportTaskVO get(String id) {
        return exportTaskService.get(id, buildSpec());
    }

    public byte[] download(String id) {
        return exportTaskService.download(id, buildSpec());
    }

    private ExportSpec<OrganizationPageReqVO, OrganizationRespVO> buildSpec() {
        return ExportSpec.<OrganizationPageReqVO, OrganizationRespVO>builder()
                .fileName("组织管理.xlsx")
                .sheetName("组织")
                .head(OrganizationRespVO.class)
                .fetcher(req -> {
                    OrganizationPageReqVO exportReq = BeanUtils.toBean(req, OrganizationPageReqVO.class);
                    exportReq.setPageNo(1);
                    exportReq.setPageSize(PageParam.PAGE_SIZE_NONE);
                    return organizationService.getOrganizationList(exportReq);
                })
                .downloadUrlPrefix("/system/organization/export")
                // 提交人归属校验：猜他人任务 ID 下载会被拒（ORG-11）
                .ownerKey(currentOwnerKey())
                .build();
    }

    private static String currentOwnerKey() {
        return String.valueOf(getLoginUserId());
    }

}
