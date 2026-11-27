-- 消息中心 · 菜单挂接 v3（幂等种子 SQL）· DEC-MSG-004（B 路线）+ DEC-MSG-005（2026-11-27 用户裁决「其他的都做了吧」）
-- 结构：消息中心(772, 目录) → 通知公告(11) / 短信管理(98) / 邮箱管理(318) / 站内信管理(332)
--       「我的站内信」走前端静态路由 /system/notify-message（铃铛跳转，无需菜单行）
-- 页面组件就地 Tn 化：src/views/system/notify/{my,message,template} + system/notice + system/sms/{channel,template,log} + system/mail/{account,template,log}
-- 注意：Tn 化页面 ≠ 通道开通；短信/邮箱通道是否真正投用由渠道/账号配置与业务接入决定（DEC-005 口径不破）
-- 回滚：UPDATE system_menu SET visible=b'0' WHERE id IN (11,98,318) OR parent_id IN (98,318);

-- 1) 恢复 772 目录形态（幂等）
UPDATE system_menu
SET type = 1,
    path = 'messages',
    component = NULL,
    component_name = NULL,
    visible = b'1',
    status = 0,
    updater = '1',
    update_time = NOW()
WHERE id = 772
  AND deleted = 0
  AND type = 2;

-- 2) 消息中心全部子树可见（通知公告 11 + 短信管理 98 子树 + 邮箱管理 318 子树 + 站内信管理 332 子树）
UPDATE system_menu
SET visible = b'1',
    updater = '1',
    update_time = NOW()
WHERE deleted = 0
  AND (
    id IN (11, 332)
    OR id IN (SELECT * FROM (SELECT id FROM system_menu WHERE deleted = 0 AND parent_id IN (772, 98, 318, 332, 333, 339)) t)
  );

-- 3) 自检
SELECT id, name, type, path, visible FROM system_menu WHERE deleted = 0 AND (id IN (772, 11, 98, 318, 332, 333, 339) OR parent_id IN (98, 318, 332, 333, 339)) ORDER BY id;
