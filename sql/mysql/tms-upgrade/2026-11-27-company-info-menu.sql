-- 企业信息管理菜单补录（全仓无记录，2026-11-27 MOD-009 / 09-企业信息管理）
-- 依据：产品需求-企业信息管理 V1.0（DEC-CI-001~003）；按钮权限 system:company-info:*
-- 幂等：按 id 存在即跳过
INSERT INTO system_menu (id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT 29001, '企业信息管理', '', 2, 15, 1, 'company-info', 'ep:office-building', 'system/company-info/index', 'SystemCompanyInfo', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE id = 29001);

INSERT INTO system_menu (id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT 29002, '企业信息查询', 'system:company-info:query', 3, 1, 29001, '', NULL, NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE id = 29002);

INSERT INTO system_menu (id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT 29003, '企业信息新增', 'system:company-info:create', 3, 2, 29001, '', NULL, NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE id = 29003);

INSERT INTO system_menu (id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT 29004, '企业信息修改', 'system:company-info:update', 3, 3, 29001, '', NULL, NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE id = 29004);

INSERT INTO system_menu (id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT 29005, '企业信息删除', 'system:company-info:delete', 3, 4, 29001, '', NULL, NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE id = 29005);
