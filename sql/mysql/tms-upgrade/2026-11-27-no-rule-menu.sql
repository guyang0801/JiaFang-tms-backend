-- 单据编号规则菜单补录（全仓无记录，2026-11-27 MOD-009 / 12-单据编号规则）
-- 依据：产品需求-单据编号规则 V1.0（DEC-NR-001~004）；按钮权限 system:no-rule:*
-- 口径：无删除能力（DEC-NR-003，只启停）；预览为只读能力（PRD §5）
-- 幂等：按 id 存在即跳过
INSERT INTO system_menu (id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT 29006, '单据编号规则', '', 2, 16, 1, 'no-rule', 'ep:set-up', 'system/no-rule/index', 'SystemNoRule', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE id = 29006);

INSERT INTO system_menu (id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT 29007, '单据编号规则查询', 'system:no-rule:query', 3, 1, 29006, '', NULL, NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE id = 29007);

INSERT INTO system_menu (id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT 29008, '单据编号规则新增', 'system:no-rule:create', 3, 2, 29006, '', NULL, NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE id = 29008);

INSERT INTO system_menu (id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT 29009, '单据编号规则修改', 'system:no-rule:update', 3, 3, 29006, '', NULL, NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE id = 29009);

INSERT INTO system_menu (id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT 29010, '单据编号规则导出', 'system:no-rule:export', 3, 4, 29006, '', NULL, NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE id = 29010);

-- 注：29011~29015 已被承运商账号管理（2026-11-27-carrier-account-menu.sql）占用，预览按钮顺延 29016
INSERT INTO system_menu (id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
SELECT 29016, '单据编号规则预览', 'system:no-rule:preview', 3, 5, 29006, '', NULL, NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM system_menu WHERE id = 29016);
