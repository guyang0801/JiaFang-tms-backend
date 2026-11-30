-- 承运商账号管理 · system_users.carrier_name 字段迁移（FEAT-M-SYS-010 / DEC-CA-001）
-- 执行方式：人工分三步顺序执行，禁止把三步合成一个无条件脚本。
--
-- 第 0 步 · 备份门禁（前置人工操作，不写在本脚本中）：
--   由 DBA / 标准备份机制完成 system_users 全表备份（mysqldump 或快照），确认备份完成后才可继续。
--   未确认备份不得执行第 2 步 DDL；本脚本不提供任何替代备份的伪 SQL。
--   回滚说明：无业务数据时可执行 ALTER TABLE system_users DROP COLUMN carrier_name;
--             已有 carrier_name 数据后禁止直接删列，只能走第 0 步的正式备份恢复流程。
--   执行记录：每次迁移登记环境、数据库实例、备份编号/时间、第 1 步检查结果、DDL 执行人、第 3 步验证结果。
--
-- 可重复执行口径：靠第 1 步人工闸门保证（非 SQL 自身幂等）——col_exists=1 时必须跳过第 2 步；
-- 跳过检查直接重复执行 ALTER 会报重复加列错误并中止，属于预期的安全失败。

-- ========= 第 1 步 · 前置检查（人工执行，肉眼确认结果后再走第 2 步） =========
-- 期望 col_exists = 0 才允许执行第 2 步；若 = 1（列已存在）→ 跳过第 2 步，直接做第 3 步验证。
SELECT COUNT(*) AS col_exists FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'system_users' AND COLUMN_NAME = 'carrier_name';

-- ========= 第 2 步 · DDL 执行（仅在第 1 步结果为 0 且第 0 步备份已确认后执行） =========
ALTER TABLE `system_users`
    ADD COLUMN `carrier_name` varchar(64) NULL COMMENT '承运商名称（FEAT-M-SYS-010，DEC-CA-001 本期文本；档案上线后升级引用）' AFTER `lock_status`;

-- ========= 第 3 步 · 迁移后验证（列存在 + 完整定义核验） =========
-- 期望：COLUMN_TYPE=varchar(64)、IS_NULLABLE=YES、
--       COLUMN_COMMENT 含「承运商名称（FEAT-M-SYS-010，DEC-CA-001」、ORDINAL_POSITION 紧随 lock_status。
-- 若列已存在但类型/长度/NULL/注释/位置任一不符 → 停止迁移并转人工修复，不得继续。
SELECT COLUMN_TYPE, IS_NULLABLE, COLUMN_COMMENT, ORDINAL_POSITION FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'system_users' AND COLUMN_NAME = 'carrier_name';

-- 存量承运商账号（account_type=2）carrier_name 允许 NULL（本期无存量承运商账号则恒 0 行）。
SELECT COUNT(*) AS carrier_account_name_missing FROM system_users WHERE account_type = 2 AND carrier_name IS NULL;
