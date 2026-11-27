package cn.iocoder.yudao.module.system.dal.dataobject.companyinfo;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 企业信息 DO（甲方主体档案，MOD-009 菜单 09，FEAT-M-SYS-009）
 *
 * 全局单表不分租户（DEC-CI-002）：yudao.tenant.ignore-tables 已登记本表；
 * 企业编码建后不可改（DEC-CI-003），uk_code 单列唯一，逻辑删除后编码仍占用（编码不回收，PRD §5）。
 */
@TableName("system_company_info")
@KeySequence("system_company_info_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CompanyInfoDO extends BaseDO {

    /**
     * 企业档案编号
     */
    @TableId
    private Long id;

    /**
     * 企业名称（主体正式抬头，单据/对外展示）
     */
    private String name;

    /**
     * 企业编码（全局唯一，建后不可改；P1 单据编号规则「公司」段取值来源）
     */
    private String code;

    /**
     * 企业简称（界面紧凑展示）
     */
    private String shortName;

    /**
     * 统一社会信用代码
     */
    private String creditCode;

    /**
     * 法定代表人
     */
    private String legalPerson;

    /**
     * 所在省市区（行政区划 area_id）
     */
    private Long areaId;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 联系人
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 联系邮箱
     */
    private String contactEmail;

    /**
     * 企业 logo URL
     */
    private String logoUrl;

    /**
     * 营业执照附件 URL
     */
    private String licenseUrl;

    /**
     * 企业简介
     */
    private String introduction;

    /**
     * 备注
     */
    private String remark;

}
