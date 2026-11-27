-- =====================================================================
-- 2026-11-26 · 租户编码补全与 NOT NULL 收敛（接 2026-11-26-tenant-code.sql）
-- 历史数据先用稳定的 LEGACY-<id> 占位，避免唯一索引冲突；执行前请备份。
-- =====================================================================

UPDATE `system_tenant`
SET `code` = CONCAT('LEGACY-', `id`)
WHERE `code` IS NULL OR `code` = '';

ALTER TABLE `system_tenant`
    MODIFY COLUMN `code` VARCHAR(64) NOT NULL COMMENT '租户编码，登录标识（集团内部分公司编号，如 JH-TJ-001）';
