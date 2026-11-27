package cn.iocoder.yudao.module.system.service.user;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.user.UserExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.user.UserPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.user.UserRespVO;
import cn.iocoder.yudao.module.system.service.common.ExportSpec;
import cn.iocoder.yudao.module.system.service.common.ExportTaskService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 用户异步导出任务适配器：菜单语义交给公共 ExportTaskService，避免复制导出任务机制（G-U05）。
 */
@Service
public class UserExportTaskService {

    @Resource
    private AdminUserService userService;

    @Resource
    private ExportTaskService exportTaskService;

    public UserExportTaskVO submit(UserPageReqVO reqVO) {
        return BeanUtils.toBean(exportTaskService.submit(reqVO, buildSpec()), UserExportTaskVO.class);
    }

    public UserExportTaskVO get(String id) {
        return BeanUtils.toBean(exportTaskService.get(id, buildSpec()), UserExportTaskVO.class);
    }

    public byte[] download(String id) {
        return exportTaskService.download(id, buildSpec());
    }

    private ExportSpec<UserPageReqVO, UserRespVO> buildSpec() {
        return ExportSpec.<UserPageReqVO, UserRespVO>builder()
                .fileName("用户列表.xlsx")
                .sheetName("用户")
                .head(UserRespVO.class)
                .fetcher(req -> {
                    UserPageReqVO exportReq = BeanUtils.toBean(req, UserPageReqVO.class);
                    exportReq.setPageNo(1);
                    exportReq.setPageSize(PageParam.PAGE_SIZE_NONE);
                    return BeanUtils.toBean(userService.getUserPage(exportReq).getList(), UserRespVO.class);
                })
                .downloadUrlPrefix("/system/user/export-task")
                .ownerKey(currentOwnerKey())
                .build();
    }

    private static String currentOwnerKey() {
        return String.valueOf(getLoginUserId());
    }

}
