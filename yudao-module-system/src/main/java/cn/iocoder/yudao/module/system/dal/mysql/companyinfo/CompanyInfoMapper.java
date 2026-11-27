package cn.iocoder.yudao.module.system.dal.mysql.companyinfo;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.companyinfo.vo.CompanyInfoPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.companyinfo.CompanyInfoDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface CompanyInfoMapper extends BaseMapperX<CompanyInfoDO> {

    default PageResult<CompanyInfoDO> selectPage(CompanyInfoPageReqVO reqVO) {
        LambdaQueryWrapperX<CompanyInfoDO> query = new LambdaQueryWrapperX<>();
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        Map<String, QueryConditionResolver.FieldMeta<CompanyInfoDO>> metas = fieldMetas();
        QueryConditionResolver.applyKeyword(query, reqVO.getKeyword(), metas);
        if (reqVO.getConditions() != null && !reqVO.getConditions().isEmpty()) {
            List<QueryConditionResolver.QueryCondition> conditions = reqVO.getConditions().stream()
                    .map(vo -> QueryConditionResolver.QueryCondition.builder()
                            .field(vo.getField()).op(vo.getOp())
                            .value(vo.getValue()).value2(vo.getValue2()).build())
                    .collect(Collectors.toList());
            QueryConditionResolver.applyConditions(query, conditions, metas);
        }
        return selectPage(reqVO, query.orderByDesc(CompanyInfoDO::getId));
    }

    /** 高级搜索字段白名单：name/code 同时作为多关键字匹配列（与契约 in_search 同源字段一致） */
    private static Map<String, QueryConditionResolver.FieldMeta<CompanyInfoDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<CompanyInfoDO>> metas = new HashMap<>();
        metas.put("name", QueryConditionResolver.FieldMeta.<CompanyInfoDO>builder()
                .column(CompanyInfoDO::getName).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("code", QueryConditionResolver.FieldMeta.<CompanyInfoDO>builder()
                .column(CompanyInfoDO::getCode).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("shortName", QueryConditionResolver.FieldMeta.<CompanyInfoDO>builder()
                .column(CompanyInfoDO::getShortName).type(QueryConditionResolver.FieldType.STRING).build());
        metas.put("creditCode", QueryConditionResolver.FieldMeta.<CompanyInfoDO>builder()
                .column(CompanyInfoDO::getCreditCode).type(QueryConditionResolver.FieldType.STRING).build());
        metas.put("contactName", QueryConditionResolver.FieldMeta.<CompanyInfoDO>builder()
                .column(CompanyInfoDO::getContactName).type(QueryConditionResolver.FieldType.STRING).build());
        metas.put("contactPhone", QueryConditionResolver.FieldMeta.<CompanyInfoDO>builder()
                .column(CompanyInfoDO::getContactPhone).type(QueryConditionResolver.FieldType.STRING).build());
        // updaterName（更新人昵称）不入白名单：库中 updater 存用户编号，按昵称筛选语义不成立（白名单外条件一律忽略）
        metas.put("updateTime", QueryConditionResolver.FieldMeta.<CompanyInfoDO>builder()
                .column(CompanyInfoDO::getUpdateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    default CompanyInfoDO selectByCode(String code) {
        return selectOne(CompanyInfoDO::getCode, code);
    }

}
