-- 承运商账号管理 · system_user_role.role_id 索引补强（V2 核实：基线 DDL 仅有 idx_user_id）
-- 用途：角色筛选 getUserRoleIdListByRoleId 按 role_id 查询用户 id 并集，避免全表扫描。
-- 本脚本自身幂等：先查 information_schema.STATISTICS，索引已存在则只输出跳过提示，不重复建索引。
-- 与字段迁移脚本相互独立，按需单独执行；执行前仍遵循标准备份门禁。

SET @idx_exists = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
     WHERE TABLE_SCHEMA = DATABASE()
       AND TABLE_NAME = 'system_user_role'
       AND INDEX_NAME = 'idx_role_id'
);

SET @ddl_sql = IF(@idx_exists = 0,
    'CREATE INDEX `idx_role_id` ON `system_user_role` (`role_id`)',
    'SELECT ''idx_role_id already exists; skipped'' AS skip_msg');
PREPARE stmt FROM @ddl_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 验证：期望 INDEX_NAME=idx_role_id、COLUMN_NAME=role_id、SEQ_IN_INDEX=1
SELECT INDEX_NAME, COLUMN_NAME, SEQ_IN_INDEX FROM information_schema.STATISTICS
 WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'system_user_role' AND INDEX_NAME = 'idx_role_id'
 ORDER BY SEQ_IN_INDEX;
