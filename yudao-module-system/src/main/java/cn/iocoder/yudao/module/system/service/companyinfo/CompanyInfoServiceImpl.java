package cn.iocoder.yudao.module.system.service.companyinfo;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo.CompanyInfoCreateReqVO;
import cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo.CompanyInfoPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo.CompanyInfoUpdateReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.companyinfo.CompanyInfoDO;
import cn.iocoder.yudao.module.system.dal.mysql.companyinfo.CompanyInfoMapper;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.COMPANY_INFO_CODE_DUPLICATE;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.COMPANY_INFO_NOT_EXISTS;
import static cn.iocoder.yudao.module.system.enums.LogRecordConstants.*;

/**
 * 企业信息 Service 实现类
 *
 * 全局单表不分租户（DEC-CI-002，ignore-tables 已登记）；编码唯一性：服务层查重 + uk_code 兜底；
 * 编码不可改：UpdateReqVO 无 code 字段（DEC-CI-003 结构性保证）。
 */
@Service
@Validated
public class CompanyInfoServiceImpl implements CompanyInfoService {

    @Resource
    private CompanyInfoMapper companyInfoMapper;

    @Override
    @LogRecord(type = SYSTEM_COMPANY_TYPE, subType = SYSTEM_COMPANY_CREATE_SUB_TYPE, bizNo = "{{#companyId}}",
            success = SYSTEM_COMPANY_CREATE_SUCCESS)
    public Long createCompanyInfo(CompanyInfoCreateReqVO createReqVO) {
        // 校验企业编码唯一
        validateCodeUnique(null, createReqVO.getCode());
        // 插入档案
        CompanyInfoDO companyInfo = BeanUtils.toBean(createReqVO, CompanyInfoDO.class);
        companyInfoMapper.insert(companyInfo);
        LogRecordContext.putVariable("companyId", companyInfo.getId());
        return companyInfo.getId();
    }

    @Override
    @LogRecord(type = SYSTEM_COMPANY_TYPE, subType = SYSTEM_COMPANY_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}",
            success = SYSTEM_COMPANY_UPDATE_SUCCESS)
    public void updateCompanyInfo(CompanyInfoUpdateReqVO updateReqVO) {
        // 校验存在（update VO 无 code 字段，编码结构性不可改）
        validateCompanyInfoExists(updateReqVO.getId());
        // 更新档案
        CompanyInfoDO updateObj = BeanUtils.toBean(updateReqVO, CompanyInfoDO.class);
        companyInfoMapper.updateById(updateObj);
    }

    @Override
    @LogRecord(type = SYSTEM_COMPANY_TYPE, subType = SYSTEM_COMPANY_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = SYSTEM_COMPANY_DELETE_SUCCESS)
    @Transactional(rollbackFor = Exception.class)
    public void deleteCompanyInfo(Long id) {
        validateCompanyInfoExists(id);
        companyInfoMapper.deleteById(id);
    }

    @Override
    @LogRecord(type = SYSTEM_COMPANY_TYPE, subType = SYSTEM_COMPANY_DELETE_LIST_SUB_TYPE, bizNo = "{{#ids.get(0)}}",
            success = SYSTEM_COMPANY_DELETE_LIST_SUCCESS)
    @Transactional(rollbackFor = Exception.class)
    public void deleteCompanyInfoList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        ids.forEach(this::validateCompanyInfoExists);
        companyInfoMapper.deleteByIds(ids);
    }

    @Override
    public CompanyInfoDO getCompanyInfo(Long id) {
        return validateCompanyInfoExists(id);
    }

    @Override
    public PageResult<CompanyInfoDO> getCompanyInfoPage(CompanyInfoPageReqVO pageReqVO) {
        return companyInfoMapper.selectPage(pageReqVO);
    }

    @Override
    public CompanyInfoDO getCompanyInfoByCode(String code) {
        if (code == null || code.isEmpty()) {
            return null;
        }
        return companyInfoMapper.selectByCode(code);
    }

    private CompanyInfoDO validateCompanyInfoExists(Long id) {
        CompanyInfoDO companyInfo = companyInfoMapper.selectById(id);
        if (companyInfo == null) {
            throw exception(COMPANY_INFO_NOT_EXISTS);
        }
        return companyInfo;
    }

    private void validateCodeUnique(Long id, String code) {
        CompanyInfoDO existing = companyInfoMapper.selectByCode(code);
        if (existing == null) {
            return;
        }
        if (id == null || !Objects.equals(existing.getId(), id)) {
            throw exception(COMPANY_INFO_CODE_DUPLICATE, code);
        }
    }

}
