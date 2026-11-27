package cn.iocoder.yudao.module.system.service.dept;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationImportExcelVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationImportRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationSaveReqVO;

import java.util.List;

/**
 * 组织管理 Service：组织专属规则（根组织保护、五级、防环、子树级联删除）全部收在此接口。
 * 操作 DeptDO（system_dept 表），不复用、不修改芋道原生 DeptService。
 */
public interface OrganizationService {

    /**
     * 获得组织分页（支持关键字/高级条件/左树子树范围）
     */
    PageResult<OrganizationRespVO> getOrganizationPage(OrganizationPageReqVO reqVO);

    /**
     * 获得组织全量列表（导出用，带上级路径与深度）
     */
    List<OrganizationRespVO> getOrganizationList(OrganizationPageReqVO reqVO);

    /**
     * 获得组织详情
     */
    OrganizationRespVO getOrganization(Long id);

    /**
     * 新增组织（父节点必须为当前租户内启用节点，深度 ≤5）
     */
    Long createOrganization(OrganizationSaveReqVO reqVO);

    /**
     * 更新组织（根组织仅允许改名称/编码/负责人/备注/排序）
     */
    void updateOrganization(OrganizationSaveReqVO reqVO);

    /**
     * 删除组织：整棵子树同事务逻辑删除；编码不回收；根组织拒绝；子树挂账号拒绝
     */
    void deleteOrganization(Long id);

    /**
     * 启停组织（前端口径 status：1 启用 / 2 停用）；根组织拒绝停用；停用子树挂账号拒绝
     */
    void updateOrganizationStatus(Long id, Integer status);

    /**
     * 移动组织：防环 + 深度校验；根组织拒绝；目标必须为当前租户内启用节点
     */
    void moveOrganization(Long id, Long parentId);

    /**
     * 批量导入组织：按行校验，失败行单独拒绝，不整批失败；导入组织为启用
     */
    OrganizationImportRespVO importOrganizationList(List<OrganizationImportExcelVO> rows);

}
