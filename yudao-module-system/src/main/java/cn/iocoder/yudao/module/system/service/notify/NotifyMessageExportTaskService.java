package cn.iocoder.yudao.module.system.service.notify;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.notify.vo.message.NotifyMessageExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.notify.vo.message.NotifyMessageExportVO;
import cn.iocoder.yudao.module.system.controller.admin.notify.vo.message.NotifyMessagePageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.notify.NotifyMessageDO;
import cn.iocoder.yudao.module.system.service.common.ExportSpec;
import cn.iocoder.yudao.module.system.service.common.ExportTaskService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 站内信消息异步导出任务适配器：菜单语义交给公共 ExportTaskService，避免复制导出任务机制（与岗位 PostExportTaskService 同构）。
 *
 * 任务归属走 ExportSpec.ownerKey（登录用户），下载/查询经归属校验；导出条件同分页（keyword+conditions，不带 pageSize）。
 */
@Service
public class NotifyMessageExportTaskService {

    @Resource
    private NotifyMessageService notifyMessageService;

    @Resource
    private ExportTaskService exportTaskService;

    public NotifyMessageExportTaskVO submit(NotifyMessagePageReqVO reqVO) {
        return BeanUtils.toBean(exportTaskService.submit(reqVO, buildSpec()), NotifyMessageExportTaskVO.class);
    }

    public NotifyMessageExportTaskVO get(String id) {
        return BeanUtils.toBean(exportTaskService.get(id, buildSpec()), NotifyMessageExportTaskVO.class);
    }

    public byte[] download(String id) {
        return exportTaskService.download(id, buildSpec());
    }

    private ExportSpec<NotifyMessagePageReqVO, NotifyMessageExportVO> buildSpec() {
        return ExportSpec.<NotifyMessagePageReqVO, NotifyMessageExportVO>builder()
                .fileName("消息记录列表.xlsx")
                .sheetName("消息记录")
                .head(NotifyMessageExportVO.class)
                .fetcher(req -> {
                    NotifyMessagePageReqVO exportReq = BeanUtils.toBean(req, NotifyMessagePageReqVO.class);
                    exportReq.setPageNo(1);
                    exportReq.setPageSize(PageParam.PAGE_SIZE_NONE);
                    List<NotifyMessageDO> list = notifyMessageService.getNotifyMessagePage(exportReq).getList();
                    // 是否已读导出为中文（布尔直出 TRUE/FALSE 不可读）；其余列由 DO 直接映射
                    List<NotifyMessageExportVO> voList = new ArrayList<>(list.size());
                    for (NotifyMessageDO message : list) {
                        NotifyMessageExportVO vo = BeanUtils.toBean(message, NotifyMessageExportVO.class);
                        vo.setReadStatus(Boolean.TRUE.equals(message.getReadStatus()) ? "已读" : "未读");
                        voList.add(vo);
                    }
                    return voList;
                })
                .downloadUrlPrefix("/system/notify-message/export-task")
                .ownerKey(currentOwnerKey())
                .build();
    }

    private static String currentOwnerKey() {
        return String.valueOf(getLoginUserId());
    }

}
