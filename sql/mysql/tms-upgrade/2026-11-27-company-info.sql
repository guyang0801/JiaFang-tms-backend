-- 企业信息管理建表（全仓新增，2026-11-27 MOD-009 / 09-企业信息管理）
-- 依据：开发设计-企业信息管理 V1.0 §4.1；全局单表不分租户（DEC-CI-002，application.yaml ignore-tables 已登记）
-- 企业编码建后不可改（DEC-CI-003）；uk_code 单列唯一，逻辑删除后编码仍占用（编码不回收，PRD §5）
CREATE TABLE IF NOT EXISTS system_company_info (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '企业档案编号',
  name          VARCHAR(80)  NOT NULL                COMMENT '企业名称',
  code          VARCHAR(32)  NOT NULL                COMMENT '企业编码（全局唯一，建后不可改；P1 编号规则「公司」段来源）',
  short_name    VARCHAR(40)  NOT NULL DEFAULT ''     COMMENT '企业简称',
  credit_code   VARCHAR(18)  NOT NULL DEFAULT ''     COMMENT '统一社会信用代码',
  legal_person  VARCHAR(30)  NOT NULL DEFAULT ''     COMMENT '法定代表人',
  area_id       BIGINT       DEFAULT NULL            COMMENT '所在省市区（行政区划 area_id）',
  address       VARCHAR(120) NOT NULL DEFAULT ''     COMMENT '详细地址',
  contact_name  VARCHAR(20)  NOT NULL DEFAULT ''     COMMENT '联系人',
  contact_phone VARCHAR(20)  NOT NULL DEFAULT ''     COMMENT '联系电话',
  contact_email VARCHAR(50)  NOT NULL DEFAULT ''     COMMENT '联系邮箱',
  logo_url      VARCHAR(512) NOT NULL DEFAULT ''     COMMENT '企业 logo URL',
  license_url   VARCHAR(512) NOT NULL DEFAULT ''     COMMENT '营业执照附件 URL',
  introduction  VARCHAR(500) NOT NULL DEFAULT ''     COMMENT '企业简介',
  remark        VARCHAR(200) NOT NULL DEFAULT ''     COMMENT '备注',
  creator       VARCHAR(64)  DEFAULT ''              COMMENT '创建者',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater       VARCHAR(64)  DEFAULT ''              COMMENT '更新者',
  update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted       BIT(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
  PRIMARY KEY (id),
  UNIQUE KEY uk_code (code)
) ENGINE = InnoDB COMMENT = '企业信息表（甲方主体档案，全局单表不分租户）';
