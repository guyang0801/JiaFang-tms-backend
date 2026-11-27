package cn.iocoder.yudao.module.system.service.permission;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RoleExportTaskVO;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RolePageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RoleRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.RoleDO;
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
 * 角色异步导出任务适配器：菜单语义交给公共 ExportTaskService，避免复制导出任务机制
 * （与岗位菜单 PostExportTaskService / 用户菜单 UserExportTaskService 同构，gap-role-export-task 闭环）。
 *
 * 任务归属走 ExportSpec.ownerKey（登录用户），下载/查询经归属校验，满足租户 V1.2 归属口径。
 */
@Service
public class RoleExportTaskService {

    @Resource
    private RoleService roleService;

    @Resource
    private AdminUserApi adminUserApi;

    @Resource
    private ExportTaskService exportTaskService;

    public RoleExportTaskVO submit(RolePageReqVO reqVO) {
        return BeanUtils.toBean(exportTaskService.submit(reqVO, buildSpec()), RoleExportTaskVO.class);
    }

    public RoleExportTaskVO get(String id) {
        return BeanUtils.toBean(exportTaskService.get(id, buildSpec()), RoleExportTaskVO.class);
    }

    public byte[] download(String id) {
        return exportTaskService.download(id, buildSpec());
    }

    private ExportSpec<RolePageReqVO, RoleRespVO> buildSpec() {
        return ExportSpec.<RolePageReqVO, RoleRespVO>builder()
                .fileName("角色列表.xlsx")
                .sheetName("角色")
                .head(RoleRespVO.class)
                .fetcher(req -> {
                    RolePageReqVO exportReq = BeanUtils.toBean(req, RolePageReqVO.class);
                    exportReq.setPageNo(1);
                    exportReq.setPageSize(PageParam.PAGE_SIZE_NONE);
                    List<RoleRespVO> list = BeanUtils.toBean(roleService.getRolePage(exportReq).getList(), RoleRespVO.class);
                    // 操作人与分页接口同口径：creator/updater 昵称批量填充（公共能力 UserDisplayUtils），禁止逐行查库
                    fillOperatorNames(list);
                    return list;
                })
                .downloadUrlPrefix("/system/role/export-task")
                .ownerKey(currentOwnerKey())
                .build();
    }

    /**
     * 操作人填充：creator→creatorName、updater→updaterName（昵称），system/seed 归「系统」，空归「-」。
     * 直接调静态封装 UserDisplayUtils，不抽私有查询逻辑、不逐行查库。
     */
    private void fillOperatorNames(List<RoleRespVO> list) {
        Set<Long> userIds = new HashSet<>();
        for (RoleRespVO vo : list) {
            Long creatorId = UserDisplayUtils.parseUserId(vo.getCreator());
            if (creatorId != null) {
                userIds.add(creatorId);
            }
            Long updaterId = UserDisplayUtils.parseUserId(vo.getUpdater());
            if (updaterId != null) {
                userIds.add(updaterId);
            }
        }
        UserDisplayUtils.fillCreatorNames(list,
                RoleRespVO::getCreator, RoleRespVO::setCreatorName, adminUserApi.getUserMap(userIds));
        UserDisplayUtils.fillCreatorNames(list,
                RoleRespVO::getUpdater, RoleRespVO::setUpdaterName, adminUserApi.getUserMap(userIds));
    }

    private static String currentOwnerKey() {
        return String.valueOf(getLoginUserId());
    }

}
