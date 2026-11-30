-- 天枢 TMS · 功能规划清单（P2/G2 V0.2）菜单基线种子（幂等）
-- 2026-11-30 菜单先行：按用户确认的一二级功能树建目录+菜单，按钮权限随各 FEAT 的 S3 落地再补。
--
-- 范围：
--   管理端 01~08：新建（01 工作台复用基线遗留顶级菜单 22429；09 系统管理沿用现有 id=1 及其子菜单，不在本文件重建）。
--   承运商端 01~05：新建（报表管理本期不建，见功能清单裁决说明）。
--   司机端（小程序）、外部对接（占位接口）：不建 Web 菜单。
--
-- ID 段（避开基线 ≤25380 与 TMS 已用 29001~29015）：
--   管理端 30000+：一级复用/新建目录 30010/30020/.../30070，二级 30011~30073。
--   承运商端 31000+：一级 31001~31005，二级 31011~31053。
--
-- 组件：所有新建叶子菜单暂挂占位组件 tms/placeholder/index（页面未开发）；
--       各 FEAT 进入 S3 落地真实页面时，务必同步 UPDATE 本菜单的 component/component_name。
--
-- 排序：工作台 sort=0（复用行），管理端 02~08 sort=1~7，系统管理沿用 sort=10，承运商端 sort=21~25。
-- 可重复执行：逐行 NOT EXISTS 防重；22429 归一化 UPDATE 幂等。

-- ========== 00 · 复用基线遗留顶级菜单 22429 作为「01 工作台」==========
UPDATE system_menu
SET name='工作台', sort=0, status=0, visible=b'1', keep_alive=b'1', always_show=b'1', deleted=b'0', updater=1, update_time=NOW()
WHERE id=22429 AND deleted=b'0';

-- ========== 01 工作台（parent=22429）==========
-- FEAT-M-DESK-001 我的桌面
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30001,'我的桌面','',2,1,22429,'desktop','tms/placeholder/index','TmsDesktop','ep:computer',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30001) t);

-- ========== 02 基础资料（30010）==========
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30010,'基础资料','',1,1,0,'/base-data','','','ep:files',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30010) t);

-- FEAT-M-BASE-001 项目管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30011,'项目管理','',2,1,30010,'project','tms/placeholder/index','TmsBaseProject','ep:collection',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30011) t);

-- FEAT-M-BASE-002 仓库信息管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30012,'仓库信息管理','',2,2,30010,'warehouse','tms/placeholder/index','TmsBaseWarehouse','ep:box',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30012) t);

-- FEAT-M-BASE-003 收货单位管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30013,'收货单位管理','',2,3,30010,'consignee','tms/placeholder/index','TmsBaseConsignee','ep:office-building',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30013) t);

-- FEAT-M-BASE-004 货物信息
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30014,'货物信息','',2,4,30010,'goods','tms/placeholder/index','TmsBaseGoods','ep:goods',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30014) t);

-- FEAT-M-BASE-005 线路管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30015,'线路管理','',2,5,30010,'route','tms/placeholder/index','TmsBaseRoute','ep:map-location',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30015) t);

-- FEAT-M-BASE-006 作业要求配置
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30016,'作业要求配置','',2,6,30010,'work-requirement','tms/placeholder/index','TmsBaseWorkRequirement','ep:set-up',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30016) t);

-- ========== 03 设置中心（30020）==========
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30020,'设置中心','',1,2,0,'/price-setting','','','ep:setting',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30020) t);

-- FEAT-M-SET-001 市场油价登记
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30021,'市场油价登记','',2,1,30020,'oil-price','tms/placeholder/index','TmsSetOilPrice','ep:coin',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30021) t);

-- FEAT-M-SET-002 油价联动系数
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30022,'油价联动系数','',2,2,30020,'oil-coefficient','tms/placeholder/index','TmsSetOilCoefficient','ep:data-analysis',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30022) t);

-- FEAT-M-SET-003 油价联动任务
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30023,'油价联动任务','',2,3,30020,'oil-task','tms/placeholder/index','TmsSetOilTask','ep:timer',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30023) t);

-- ========== 04 运力资源（30030）==========
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30030,'运力资源','',1,3,0,'/capacity','','','ep:van',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30030) t);

-- FEAT-M-RES-001 承运商档案
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30031,'承运商档案','',2,1,30030,'carrier','tms/placeholder/index','TmsResCarrier','ep:briefcase',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30031) t);

-- FEAT-M-RES-002 司机档案
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30032,'司机档案','',2,2,30030,'driver','tms/placeholder/index','TmsResDriver','ep:user',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30032) t);

-- FEAT-M-RES-003 车辆档案
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30033,'车辆档案','',2,3,30030,'vehicle','tms/placeholder/index','TmsResVehicle','ep:van',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30033) t);

-- FEAT-M-RES-004 运力资源池
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30034,'运力资源池','',2,4,30030,'pool','tms/placeholder/index','TmsResPool','ep:place',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30034) t);

-- FEAT-M-RES-005 运输合同管理（合同台账+承运商合同价合并）
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30035,'运输合同管理','',2,5,30030,'contract','tms/placeholder/index','TmsResContract','ep:document',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30035) t);

-- ========== 05 运输管理（30040）==========
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30040,'运输管理','',1,4,0,'/transport','','','ep:ship',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30040) t);

-- FEAT-M-TRN-001 订单管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30041,'订单管理','',2,1,30040,'order','tms/placeholder/index','TmsTrnOrder','ep:list',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30041) t);

-- FEAT-M-TRN-002 运单管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30042,'运单管理','',2,2,30040,'waybill','tms/placeholder/index','TmsTrnWaybill','ep:tickets',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30042) t);

-- FEAT-M-TRN-003 在途管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30043,'在途管理','',2,3,30040,'transit','tms/placeholder/index','TmsTrnTransit','ep:location',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30043) t);

-- ========== 06 异常管理（30050）==========
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30050,'异常管理','',1,5,0,'/exception','','','ep:warning',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30050) t);

-- FEAT-M-EXC-001 异常事件
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30051,'异常事件','',2,1,30050,'event','tms/placeholder/index','TmsExcEvent','ep:warning',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30051) t);

-- FEAT-M-EXC-002 异常规则配置
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30052,'异常规则配置','',2,2,30050,'rule','tms/placeholder/index','TmsExcRule','ep:set-up',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30052) t);

-- ========== 07 成本与结算（30060）==========
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30060,'成本与结算','',1,6,0,'/settlement','','','ep:money',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30060) t);

-- FEAT-M-SET-004 成本账单
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30061,'成本账单','',2,1,30060,'cost-bill','tms/placeholder/index','TmsSetCostBill','ep:money',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30061) t);

-- FEAT-M-SET-005 成本对账单
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30062,'成本对账单','',2,2,30060,'cost-statement','tms/placeholder/index','TmsSetCostStatement','ep:notebook',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30062) t);

-- FEAT-M-SET-006 进项票管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30063,'进项票管理','',2,3,30060,'input-invoice','tms/placeholder/index','TmsSetInputInvoice','ep:ticket',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30063) t);

-- FEAT-M-SET-007 支付提报
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30064,'支付提报','',2,4,30060,'payment-submit','tms/placeholder/index','TmsSetPaymentSubmit','ep:credit-card',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30064) t);

-- FEAT-M-SET-008 支付管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30065,'支付管理','',2,5,30060,'payment','tms/placeholder/index','TmsSetPayment','ep:wallet',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30065) t);

-- ========== 08 报表分析（30070）==========
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30070,'报表分析','',1,7,0,'/report-analysis','','','ep:trend-charts',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30070) t);

-- FEAT-M-RPT-001 运输看板
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30071,'运输看板','',2,1,30070,'transport-board','tms/placeholder/index','TmsRptTransportBoard','ep:data-board',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30071) t);

-- FEAT-M-RPT-002 成本分析（二期）
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30072,'成本分析','',2,2,30070,'cost-analysis','tms/placeholder/index','TmsRptCostAnalysis','ep:data-analysis',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30072) t);

-- FEAT-M-RPT-003 报表订阅配置（二期）
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 30073,'报表订阅配置','',2,3,30070,'subscription','tms/placeholder/index','TmsRptSubscription','ep:bell',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=30073) t);

-- ========== 承运商端 · 01 我的资料（31001）==========
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31001,'我的资料','',1,21,0,'/carrier-info','','','ep:avatar',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31001) t);

-- FEAT-C-INFO-001 企业资料
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31011,'企业资料','',2,1,31001,'company','tms/placeholder/index','CarrierInfoCompany','ep:office-building',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31011) t);

-- FEAT-C-INFO-002 我的合同
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31012,'我的合同','',2,2,31001,'contract','tms/placeholder/index','CarrierInfoContract','ep:document',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31012) t);

-- FEAT-C-INFO-003 司机管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31013,'司机管理','',2,3,31001,'driver','tms/placeholder/index','CarrierInfoDriver','ep:user',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31013) t);

-- FEAT-C-INFO-004 车辆管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31014,'车辆管理','',2,4,31001,'vehicle','tms/placeholder/index','CarrierInfoVehicle','ep:van',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31014) t);

-- FEAT-C-INFO-005 我的考核（二期）
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31015,'我的考核','',2,5,31001,'assessment','tms/placeholder/index','CarrierInfoAssessment','ep:medal',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31015) t);

-- ========== 承运商端 · 02 运输管理（31002）==========
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31002,'运输管理','',1,22,0,'/carrier-transport','','','ep:ship',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31002) t);

-- FEAT-C-TRN-001 订单管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31021,'订单管理','',2,1,31002,'order','tms/placeholder/index','CarrierTrnOrder','ep:list',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31021) t);

-- FEAT-C-TRN-002 配载管理（承运商自主配载）
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31022,'配载管理','',2,2,31002,'loading','tms/placeholder/index','CarrierTrnLoading','ep:grid',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31022) t);

-- FEAT-C-TRN-003 运单管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31023,'运单管理','',2,3,31002,'waybill','tms/placeholder/index','CarrierTrnWaybill','ep:tickets',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31023) t);

-- FEAT-C-TRN-004 在途管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31024,'在途管理','',2,4,31002,'transit','tms/placeholder/index','CarrierTrnTransit','ep:location',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31024) t);

-- ========== 承运商端 · 03 异常管理（31003）==========
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31003,'异常管理','',1,23,0,'/carrier-exception','','','ep:warning',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31003) t);

-- FEAT-C-EXC-001 收入事件管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31031,'收入事件管理','',2,1,31003,'income-event','tms/placeholder/index','CarrierExcIncome','ep:warning',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31031) t);

-- FEAT-C-EXC-002 成本事件管理
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31032,'成本事件管理','',2,2,31003,'cost-event','tms/placeholder/index','CarrierExcCost','ep:warning',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31032) t);

-- ========== 承运商端 · 04 应收管理（31004）==========
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31004,'应收管理','',1,24,0,'/carrier-receivable','','','ep:money',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31004) t);

-- FEAT-C-AR-001 收入账单
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31041,'收入账单','',2,1,31004,'income-bill','tms/placeholder/index','CarrierArIncomeBill','ep:coin',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31041) t);

-- FEAT-C-AR-002 收入对账单
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31042,'收入对账单','',2,2,31004,'income-statement','tms/placeholder/index','CarrierArIncomeStatement','ep:notebook',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31042) t);

-- FEAT-C-AR-003 发票管理（二期）
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31043,'发票管理','',2,3,31004,'invoice','tms/placeholder/index','CarrierArInvoice','ep:ticket',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31043) t);

-- ========== 承运商端 · 05 应付管理（31005）==========
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31005,'应付管理','',1,25,0,'/carrier-payable','','','ep:wallet',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31005) t);

-- FEAT-C-AP-001 成本账单
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31051,'成本账单','',2,1,31005,'cost-bill','tms/placeholder/index','CarrierApCostBill','ep:coin',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31051) t);

-- FEAT-C-AP-002 成本对账单
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31052,'成本对账单','',2,2,31005,'cost-statement','tms/placeholder/index','CarrierApCostStatement','ep:notebook',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31052) t);

-- FEAT-C-AP-003 支付管理（二期）
INSERT INTO system_menu (id,name,permission,type,sort,parent_id,path,component,component_name,icon,status,visible,keep_alive,always_show,creator,updater,create_time,update_time,deleted)
SELECT 31053,'支付管理','',2,3,31005,'payment','tms/placeholder/index','CarrierApPayment','ep:wallet',status,visible,keep_alive,always_show,1,1,NOW(),NOW(),deleted
FROM system_menu WHERE id=1
  AND NOT EXISTS (SELECT 1 FROM (SELECT 1 AS x FROM system_menu WHERE id=31053) t);
