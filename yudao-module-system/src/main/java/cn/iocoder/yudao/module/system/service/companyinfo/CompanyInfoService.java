package cn.iocoder.yudao.module.system.service.companyinfo;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo.CompanyInfoCreateReqVO;
import cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo.CompanyInfoPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo.CompanyInfoUpdateReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.companyinfo.CompanyInfoDO;

import java.util.List;

/**
 * 企业信息 Service 接口（甲方主体档案，MOD-009 菜单 09）
 *
 * 口径：全局单表不分租户（DEC-CI-002）；企业编码建后不可改（DEC-CI-003，UpdateReqVO 结构性无 code）；
 * 档案无状态机（DEC-CI-004），生命周期只有建档→维护→删除。
 */
public interface CompanyInfoService {

    /**
     * 创建企业档案
     *
     * @param createReqVO 创建信息（含企业编码，唯一性校验）
     * @return 档案编号
     */
    Long createCompanyInfo(CompanyInfoCreateReqVO createReqVO);

    /**
     * 更新企业档案（编码不可改）
     *
     * @param updateReqVO 更新信息
     */
    void updateCompanyInfo(CompanyInfoUpdateReqVO updateReqVO);

    /**
     * 删除企业档案
     *
     * @param id 档案编号
     */
    void deleteCompanyInfo(Long id);

    /**
     * 批量删除企业档案
     *
     * @param ids 档案编号列表
     */
    void deleteCompanyInfoList(List<Long> ids);

    /**
     * 获得企业档案详情
     *
     * @param id 档案编号
     * @return 档案 DO
     */
    CompanyInfoDO getCompanyInfo(Long id);

    /**
     * 获得企业档案分页
     *
     * @param pageReqVO 分页请求（keyword 多关键字 + conditions 高级搜索）
     * @return 分页结果
     */
    PageResult<CompanyInfoDO> getCompanyInfoPage(CompanyInfoPageReqVO pageReqVO);

    /**
     * 按编码查档案（P1 编号规则「公司」段取值入口预留）
     *
     * @param code 企业编码
     * @return 档案 DO，可能为 null
     */
    CompanyInfoDO getCompanyInfoByCode(String code);

}
