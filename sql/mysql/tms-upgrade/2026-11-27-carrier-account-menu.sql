-- 承运商账号管理 · 菜单种子（幂等；MOD-009 菜单 10 / FEAT-M-SYS-010）
-- 主菜单 29011 + 按钮 29012~29015（查询/新增/修改/删除）+ 29017（导出），父级=系统管理(1)，照企业信息管理(29001)先例
-- 29016 与单据编号规则冲突，导出按钮改用 29017；本文件可重复执行（WHERE NOT EXISTS 防重）
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 29011,'承运商账号管理','',2,16,1,'carrier-account','system/carrier-account/index','SystemCarrierAccount','ep:van',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=29001
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=29011) t);

INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 29012,'承运商账号查询','system:carrier-account:query',3,1,29011,'','','',NULL,status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=29002
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=29012) t);

INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 29013,'承运商账号新增','system:carrier-account:create',3,2,29011,'','','',NULL,status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=29003
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=29013) t);

INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 29014,'承运商账号修改','system:carrier-account:update',3,3,29011,'','','',NULL,status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=29004
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=29014) t);

INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 29015,'承运商账号删除','system:carrier-account:delete',3,4,29011,'','','',NULL,status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=29005
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=29015) t);

-- 导出按钮：原方案 29016 与单据编号规则冲突，改用 29017（幂等 WHERE NOT EXISTS）
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 29017,'承运商账号导出','system:carrier-account:export',3,5,29011,'','','',NULL,status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=29001
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=29017) t);
