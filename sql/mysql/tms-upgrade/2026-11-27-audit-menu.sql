-- 操作日志与审计 · 菜单种子（幂等 UPDATE 修正式；MOD-009 / FEAT-M-SYS-013）
-- 开发库实态：id=21 操作日志与审计（parent=1）；id=12 审计日志、id=22 登录日志隐藏；id=63 日志导出按钮随迁至 21
-- 本文件可重复执行（UPDATE 幂等）

-- 1. 主菜单 21：挂到系统管理(1)下，path=audit，指向 S3 冻结原型 system/audit/index
UPDATE system_menu
SET name = '操作日志与审计',
    parent_id = 1,
    path = 'audit',
    component = 'system/audit/index',
    component_name = 'SystemAudit',
    sort = 99,
    type = 2,
    status = 0,
    update_time = NOW()
WHERE id = 21;

-- 2. 隐藏原生旧入口：12 审计日志、22 登录日志（统一并入 21 三 Tab）
UPDATE system_menu
SET visible = b'0',
    update_time = NOW()
WHERE id IN (12, 22);

-- 3. 按钮 63 日志导出：权限串固化为 system:operate-log:export，随迁为 21 子级
UPDATE system_menu
SET parent_id = 21,
    permission = 'system:operate-log:export',
    name = '日志导出',
    update_time = NOW()
WHERE id = 63;
