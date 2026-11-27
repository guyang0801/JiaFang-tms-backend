package cn.iocoder.yudao.module.system.service.dept;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.post.PostExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.post.PostPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.post.PostRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dept.PostDO;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.service.common.ExportSpec;
import cn.iocoder.yudao.module.system.service.common.ExportTaskService;
import cn.iocoder.yudao.module.system.service.common.UserDisplayUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 岗位异步导出任务适配器：菜单语义交给公共 ExportTaskService，避免复制导出任务机制（与用户菜单 UserExportTaskService 同构）。
 *
 * 任务归属走 ExportSpec.ownerKey（登录用户），下载/查询经 readableTask 归属校验，满足租户 V1.2 归属口径。
 */
@Service
public class PostExportTaskService {

    @Resource
    private PostService postService;

    @Resource
    private AdminUserApi adminUserApi;

    @Resource
    private ExportTaskService exportTaskService;

    public PostExportTaskVO submit(PostPageReqVO reqVO) {
        return BeanUtils.toBean(exportTaskService.submit(reqVO, buildSpec()), PostExportTaskVO.class);
    }

    public PostExportTaskVO get(String id) {
        return BeanUtils.toBean(exportTaskService.get(id, buildSpec()), PostExportTaskVO.class);
    }

    public byte[] download(String id) {
        return exportTaskService.download(id, buildSpec());
    }

    private ExportSpec<PostPageReqVO, PostRespVO> buildSpec() {
        return ExportSpec.<PostPageReqVO, PostRespVO>builder()
                .fileName("岗位列表.xlsx")
                .sheetName("岗位")
                .head(PostRespVO.class)
                .fetcher(req -> {
                    PostPageReqVO exportReq = BeanUtils.toBean(req, PostPageReqVO.class);
                    exportReq.setPageNo(1);
                    exportReq.setPageSize(PageParam.PAGE_SIZE_NONE);
                    List<PostRespVO> list = BeanUtils.toBean(postService.getPostPage(exportReq).getList(), PostRespVO.class);
                    // 操作人与分页接口同口径：creator 昵称批量填充（公共能力 UserDisplayUtils），禁止逐行查库
                    Set<Long> userIds = new HashSet<>();
                    for (PostRespVO vo : list) {
                        Long userId = UserDisplayUtils.parseUserId(vo.getCreator());
                        if (userId != null) {
                            userIds.add(userId);
                        }
                    }
                    UserDisplayUtils.fillCreatorNames(list,
                            PostRespVO::getCreator, PostRespVO::setCreatorName, adminUserApi.getUserMap(userIds));
                    return list;
                })
                .downloadUrlPrefix("/system/post/export-task")
                .ownerKey(currentOwnerKey())
                .build();
    }

    private static String currentOwnerKey() {
        return String.valueOf(getLoginUserId());
    }

}
