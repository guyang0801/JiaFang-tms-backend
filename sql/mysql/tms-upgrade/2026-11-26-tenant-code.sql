-- =====================================================================
-- 2026-11-26 · 登录标识改判为「租户编码」（DEC-008，supersedes DEC-001/004）
-- 目的：system_tenant 增加 code 列作为登录标识；全局唯一、建后不可改、删除不回收。
-- 适用：MySQL 8
-- 执行前请备份 system_tenant。
-- =====================================================================

ALTER TABLE `system_tenant`
    ADD COLUMN `code` VARCHAR(64) NULL COMMENT '租户编码，登录标识（集团内部分公司编号，如 JH-TJ-001）' AFTER `id`;

-- 唯一索引：允许多个 NULL 以兼容历史数据；业务层新增租户时必填且唯一校验。
CREATE UNIQUE INDEX `uk_system_tenant_code` ON `system_tenant` (`code`);

-- 平台租户（芋道租户 1，改名「集团总部」）示例编码；按实际总部编号调整
-- UPDATE `system_tenant` SET `code` = 'JH-HEAD' WHERE `id` = 1;
