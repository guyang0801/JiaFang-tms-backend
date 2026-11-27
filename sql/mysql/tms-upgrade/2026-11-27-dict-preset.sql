-- =====================================================================
-- 2026-11-27 · 字典管理 S5 预置种子（开发设计-字典管理 V1.1 §5.3，DEC-DICT-004/007）
-- 目的：预置字典类型 tms_order_status（运单状态）+ 十二态数据行，
--       label/value/colorType 按《佳禾TMS统一状态字典》V8.0 逐字照抄，禁增删改键值。
-- 说明：common_status（通用启停）原生已预置，不重复插入；
--       幂等可重放：按 type / dict_type+value 存在性守卫，重复执行不产生重复行。
-- 适用：MySQL 8
-- =====================================================================

-- 1. 预置字典类型：运单状态（tms_order_status）
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `updater`)
SELECT '运单状态', 'tms_order_status', 0,
       '统一状态字典 V8.0：全系统唯一状态表，十二态禁改（DEC-DICT-004 锁定）', 'seed', 'seed'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `system_dict_type`
    WHERE `type` = 'tms_order_status' AND `deleted` = b'0'
);

-- 2. 运单十二态数据行（V8.0 定稿：split 待分单 info → … → done 已完成 success，一个不多一个不少）
INSERT INTO `system_dict_data`
    (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `remark`, `creator`, `updater`)
SELECT t.seq, t.label, t.value, 'tms_order_status', 0, t.color_type, 'V8.0 定稿禁改', 'seed', 'seed'
FROM (
    SELECT  1 AS seq, '待分单'     AS label, 'split'           AS value, 'info'    AS color_type UNION ALL
    SELECT  2, '待配载', 'load_plan', 'warning' UNION ALL
    SELECT  3, '待派车', 'dispatch', 'primary' UNION ALL
    SELECT  4, '待到车', 'arrive', 'primary' UNION ALL
    SELECT  5, '待装车', 'loading', 'primary' UNION ALL
    SELECT  6, '待发车', 'depart', 'info' UNION ALL
    SELECT  7, '待到货', 'delivery', 'info' UNION ALL
    SELECT  8, '待卸货', 'unload', 'primary' UNION ALL
    SELECT  9, '待签收', 'sign', 'default' UNION ALL
    SELECT 10, '待回单提交', 'receipt_submit', 'warning' UNION ALL
    SELECT 11, '待回单确认', 'receipt_confirm', 'warning' UNION ALL
    SELECT 12, '已完成', 'done', 'success'
) t
WHERE NOT EXISTS (
    SELECT 1 FROM `system_dict_data` d
    WHERE d.`dict_type` = 'tms_order_status' AND d.`value` = t.value AND d.`deleted` = b'0'
);

-- 3. 幂等自检：类型 1 行、数据 12 行；不满足请勿继续 S5 毕业
-- SELECT COUNT(*) FROM system_dict_type WHERE type = 'tms_order_status' AND deleted = b'0';   -- 期望 1
-- SELECT COUNT(*) FROM system_dict_data WHERE dict_type = 'tms_order_status' AND deleted = b'0'; -- 期望 12
