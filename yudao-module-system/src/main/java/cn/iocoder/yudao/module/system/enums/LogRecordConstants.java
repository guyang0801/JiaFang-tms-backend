package cn.iocoder.yudao.module.system.enums;

/**
 * System 操作日志枚举
 * 目的：统一管理，也减少 Service 里各种“复杂”字符串
 *
 * @author 芋道源码
 */
public interface LogRecordConstants {

    // ======================= SYSTEM_USER 用户 =======================

    String SYSTEM_USER_TYPE = "SYSTEM 用户";
    String SYSTEM_USER_CREATE_SUB_TYPE = "创建用户";
    String SYSTEM_USER_CREATE_SUCCESS = "创建了用户【{{#user.nickname}}】";
    String SYSTEM_USER_UPDATE_SUB_TYPE = "更新用户";
    String SYSTEM_USER_UPDATE_SUCCESS = "更新了用户【{{#user.nickname}}】: {_DIFF{#updateReqVO}}";
    String SYSTEM_USER_DELETE_SUB_TYPE = "删除用户";
    String SYSTEM_USER_DELETE_SUCCESS = "删除了用户【{{#user.nickname}}】";
    String SYSTEM_USER_UPDATE_PASSWORD_SUB_TYPE = "重置用户密码";
    String SYSTEM_USER_UPDATE_PASSWORD_SUCCESS = "重置了用户【{{#nickname}}】的密码";

    // ======================= SYSTEM_ROLE 角色 =======================

    String SYSTEM_ROLE_TYPE = "SYSTEM 角色";
    String SYSTEM_ROLE_CREATE_SUB_TYPE = "创建角色";
    String SYSTEM_ROLE_CREATE_SUCCESS = "创建了角色【{{#role.name}}】";
    String SYSTEM_ROLE_UPDATE_SUB_TYPE = "更新角色";
    String SYSTEM_ROLE_UPDATE_SUCCESS = "更新了角色【{{#role.name}}】: {_DIFF{#updateReqVO}}";
    String SYSTEM_ROLE_DELETE_SUB_TYPE = "删除角色";
    String SYSTEM_ROLE_DELETE_SUCCESS = "删除了角色【{{#role.name}}】";

    // ======================= SYSTEM_TENANT 租户 =======================

    String SYSTEM_TENANT_TYPE = "SYSTEM 租户";
    String SYSTEM_TENANT_CREATE_SUB_TYPE = "创建租户";
    String SYSTEM_TENANT_CREATE_SUCCESS = "创建了租户【{{#createReqVO.name}}】";
    String SYSTEM_TENANT_UPDATE_SUB_TYPE = "更新租户";
    String SYSTEM_TENANT_UPDATE_SUCCESS = "更新了租户【{{#updateReqVO.name}}】";
    String SYSTEM_TENANT_UPDATE_STATUS_SUB_TYPE = "更新租户状态";
    String SYSTEM_TENANT_UPDATE_STATUS_SUCCESS = "将租户【{{#id}}】状态修改为 {{#status}}（1 启用 2 停用）";
    String SYSTEM_TENANT_DELETE_SUB_TYPE = "删除租户";
    String SYSTEM_TENANT_DELETE_SUCCESS = "删除了租户【{{#id}}】";
    String SYSTEM_TENANT_DELETE_LIST_SUB_TYPE = "批量删除租户";
    String SYSTEM_TENANT_DELETE_LIST_SUCCESS = "批量删除了租户，ids={{#ids}}";

    // ======================= SYSTEM_DEPT 部门 =======================

    String SYSTEM_DEPT_TYPE = "SYSTEM 部门";
    String SYSTEM_DEPT_CREATE_SUB_TYPE = "创建部门";
    String SYSTEM_DEPT_CREATE_SUCCESS = "创建了部门【{{#createReqVO.name}}】";
    String SYSTEM_DEPT_UPDATE_SUB_TYPE = "更新部门";
    String SYSTEM_DEPT_UPDATE_SUCCESS = "更新了部门【{{#updateReqVO.name}}】";
    String SYSTEM_DEPT_DELETE_SUB_TYPE = "删除部门";
    String SYSTEM_DEPT_DELETE_SUCCESS = "删除了部门【{{#id}}】";
    String SYSTEM_DEPT_DELETE_LIST_SUB_TYPE = "批量删除部门";
    String SYSTEM_DEPT_DELETE_LIST_SUCCESS = "批量删除了部门，ids={{#ids}}";

    // ======================= SYSTEM_ORGANIZATION 组织 =======================

    String SYSTEM_ORG_TYPE = "SYSTEM 组织";
    String SYSTEM_ORG_CREATE_SUB_TYPE = "创建组织";
    String SYSTEM_ORG_CREATE_SUCCESS = "创建了组织【{{#reqVO.name}}】";
    String SYSTEM_ORG_UPDATE_SUB_TYPE = "更新组织";
    String SYSTEM_ORG_UPDATE_SUCCESS = "更新了组织【{{#reqVO.name}}】";
    String SYSTEM_ORG_UPDATE_STATUS_SUB_TYPE = "更新组织状态";
    String SYSTEM_ORG_UPDATE_STATUS_SUCCESS = "将组织【{{#id}}】状态修改为 {{#status}}（1 启用 2 停用）";
    String SYSTEM_ORG_DELETE_SUB_TYPE = "删除组织";
    String SYSTEM_ORG_DELETE_SUCCESS = "删除了组织【{{#id}}】";
    String SYSTEM_ORG_MOVE_SUB_TYPE = "移动组织";
    String SYSTEM_ORG_MOVE_SUCCESS = "将组织【{{#id}}】移动至父级 {{#parentId}}";

    // ======================= SYSTEM_POST 岗位 =======================

    String SYSTEM_POST_TYPE = "SYSTEM 岗位";
    String SYSTEM_POST_CREATE_SUB_TYPE = "创建岗位";
    String SYSTEM_POST_CREATE_SUCCESS = "创建了岗位【{{#createReqVO.name}}】";
    String SYSTEM_POST_UPDATE_SUB_TYPE = "更新岗位";
    String SYSTEM_POST_UPDATE_SUCCESS = "更新了岗位【{{#updateReqVO.name}}】";
    String SYSTEM_POST_DELETE_SUB_TYPE = "删除岗位";
    String SYSTEM_POST_DELETE_SUCCESS = "删除了岗位【{{#id}}】";
    String SYSTEM_POST_DELETE_LIST_SUB_TYPE = "批量删除岗位";
    String SYSTEM_POST_DELETE_LIST_SUCCESS = "批量删除了岗位，ids={{#ids}}";

    // ======================= SYSTEM_MENU 菜单 =======================

    String SYSTEM_MENU_TYPE = "SYSTEM 菜单";
    String SYSTEM_MENU_CREATE_SUB_TYPE = "创建菜单";
    String SYSTEM_MENU_CREATE_SUCCESS = "创建了菜单【{{#createReqVO.name}}】";
    String SYSTEM_MENU_UPDATE_SUB_TYPE = "更新菜单";
    String SYSTEM_MENU_UPDATE_SUCCESS = "更新了菜单【{{#updateReqVO.name}}】";
    String SYSTEM_MENU_DELETE_SUB_TYPE = "删除菜单";
    String SYSTEM_MENU_DELETE_SUCCESS = "删除了菜单【{{#id}}】";
    String SYSTEM_MENU_DELETE_LIST_SUB_TYPE = "批量删除菜单";
    String SYSTEM_MENU_DELETE_LIST_SUCCESS = "批量删除了菜单，ids={{#ids}}";

    // ======================= SYSTEM_DICT_TYPE 字典类型 =======================

    String SYSTEM_DICT_TYPE_TYPE = "SYSTEM 字典类型";
    String SYSTEM_DICT_TYPE_CREATE_SUB_TYPE = "创建字典类型";
    String SYSTEM_DICT_TYPE_CREATE_SUCCESS = "创建了字典类型【{{#createReqVO.name}}】";
    String SYSTEM_DICT_TYPE_UPDATE_SUB_TYPE = "更新字典类型";
    String SYSTEM_DICT_TYPE_UPDATE_SUCCESS = "更新了字典类型【{{#updateReqVO.name}}】";
    String SYSTEM_DICT_TYPE_DELETE_SUB_TYPE = "删除字典类型";
    String SYSTEM_DICT_TYPE_DELETE_SUCCESS = "删除了字典类型【{{#id}}】";
    String SYSTEM_DICT_TYPE_DELETE_LIST_SUB_TYPE = "批量删除字典类型";
    String SYSTEM_DICT_TYPE_DELETE_LIST_SUCCESS = "批量删除了字典类型，ids={{#ids}}";

    // ======================= SYSTEM_DICT_DATA 字典数据 =======================

    String SYSTEM_DICT_DATA_TYPE = "SYSTEM 字典数据";
    String SYSTEM_DICT_DATA_CREATE_SUB_TYPE = "创建字典数据";
    String SYSTEM_DICT_DATA_CREATE_SUCCESS = "创建了字典数据【{{#createReqVO.label}}】";
    String SYSTEM_DICT_DATA_UPDATE_SUB_TYPE = "更新字典数据";
    String SYSTEM_DICT_DATA_UPDATE_SUCCESS = "更新了字典数据【{{#updateReqVO.label}}】";
    String SYSTEM_DICT_DATA_DELETE_SUB_TYPE = "删除字典数据";
    String SYSTEM_DICT_DATA_DELETE_SUCCESS = "删除了字典数据【{{#id}}】";
    String SYSTEM_DICT_DATA_DELETE_LIST_SUB_TYPE = "批量删除字典数据";
    String SYSTEM_DICT_DATA_DELETE_LIST_SUCCESS = "批量删除了字典数据，ids={{#ids}}";

    // ======================= SYSTEM_NOTICE 公告 =======================

    String SYSTEM_NOTICE_TYPE = "SYSTEM 公告";
    String SYSTEM_NOTICE_CREATE_SUB_TYPE = "创建公告";
    String SYSTEM_NOTICE_CREATE_SUCCESS = "创建了公告【{{#createReqVO.title}}】";
    String SYSTEM_NOTICE_UPDATE_SUB_TYPE = "更新公告";
    String SYSTEM_NOTICE_UPDATE_SUCCESS = "更新了公告【{{#updateReqVO.title}}】";
    String SYSTEM_NOTICE_DELETE_SUB_TYPE = "删除公告";
    String SYSTEM_NOTICE_DELETE_SUCCESS = "删除了公告【{{#id}}】";
    String SYSTEM_NOTICE_DELETE_LIST_SUB_TYPE = "批量删除公告";
    String SYSTEM_NOTICE_DELETE_LIST_SUCCESS = "批量删除了公告，ids={{#ids}}";

    // ======================= SYSTEM_NOTIFY_TEMPLATE 通知模板 =======================

    String SYSTEM_NOTIFY_TEMPLATE_TYPE = "SYSTEM 通知模板";
    String SYSTEM_NOTIFY_TEMPLATE_CREATE_SUB_TYPE = "创建通知模板";
    String SYSTEM_NOTIFY_TEMPLATE_CREATE_SUCCESS = "创建了通知模板【{{#createReqVO.name}}】";
    String SYSTEM_NOTIFY_TEMPLATE_UPDATE_SUB_TYPE = "更新通知模板";
    String SYSTEM_NOTIFY_TEMPLATE_UPDATE_SUCCESS = "更新了通知模板【{{#updateReqVO.name}}】";
    String SYSTEM_NOTIFY_TEMPLATE_DELETE_SUB_TYPE = "删除通知模板";
    String SYSTEM_NOTIFY_TEMPLATE_DELETE_SUCCESS = "删除了通知模板【{{#id}}】";
    String SYSTEM_NOTIFY_TEMPLATE_DELETE_LIST_SUB_TYPE = "批量删除通知模板";
    String SYSTEM_NOTIFY_TEMPLATE_DELETE_LIST_SUCCESS = "批量删除了通知模板，ids={{#ids}}";

    // ======================= SYSTEM_COMPANY 企业信息 =======================

    String SYSTEM_COMPANY_TYPE = "SYSTEM 企业信息";
    String SYSTEM_COMPANY_CREATE_SUB_TYPE = "创建企业信息";
    String SYSTEM_COMPANY_CREATE_SUCCESS = "创建了企业信息【{{#createReqVO.name}}】";
    String SYSTEM_COMPANY_UPDATE_SUB_TYPE = "更新企业信息";
    String SYSTEM_COMPANY_UPDATE_SUCCESS = "更新了企业信息【{{#updateReqVO.name}}】";
    String SYSTEM_COMPANY_DELETE_SUB_TYPE = "删除企业信息";
    String SYSTEM_COMPANY_DELETE_SUCCESS = "删除了企业信息【{{#id}}】";
    String SYSTEM_COMPANY_DELETE_LIST_SUB_TYPE = "批量删除企业信息";
    String SYSTEM_COMPANY_DELETE_LIST_SUCCESS = "批量删除了企业信息，ids={{#ids}}";

    // ======================= SYSTEM_AUDIT 权限拦截（G-LOG-02 越权留痕） =======================

    String SYSTEM_AUDIT_TYPE = "SYSTEM 权限拦截";
    String SYSTEM_AUDIT_AUTH_DENIED_SUB_TYPE = "auth_denied";
    String SYSTEM_AUDIT_AUTH_DENIED_ACTION = "越权访问【{}】";

}
