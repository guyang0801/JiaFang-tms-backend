package cn.iocoder.yudao.module.system.dal.mysql.sms;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.sms.vo.template.SmsTemplatePageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.sms.vo.template.SmsTemplateQueryConditionVO;
import cn.iocoder.yudao.module.system.dal.dataobject.sms.SmsTemplateDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface SmsTemplateMapper extends BaseMapperX<SmsTemplateDO> {

    default SmsTemplateDO selectByCode(String code) {
        return selectOne(SmsTemplateDO::getCode, code);
    }

    default PageResult<SmsTemplateDO> selectPage(SmsTemplatePageReqVO reqVO) {
        LambdaQueryWrapperX<SmsTemplateDO> query = new LambdaQueryWrapperX<SmsTemplateDO>()
                .eqIfPresent(SmsTemplateDO::getType, reqVO.getType())
                .eqIfPresent(SmsTemplateDO::getStatus, reqVO.getStatus())
                .likeIfPresent(SmsTemplateDO::getCode, reqVO.getCode())
                .likeIfPresent(SmsTemplateDO::getContent, reqVO.getContent())
                .likeIfPresent(SmsTemplateDO::getApiTemplateId, reqVO.getApiTemplateId())
                .eqIfPresent(SmsTemplateDO::getChannelId, reqVO.getChannelId())
                .betweenIfPresent(SmsTemplateDO::getCreateTime, reqVO.getCreateTime());
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        applyQueryConditions(query, reqVO.getKeyword(), reqVO.getConditions(), fieldMetas());
        return selectPage(reqVO, query.orderByDesc(SmsTemplateDO::getId));
    }

    /** 短信模板高级搜索字段白名单：name/code/content 同时作为多关键字匹配列 */
    private static Map<String, QueryConditionResolver.FieldMeta<SmsTemplateDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<SmsTemplateDO>> metas = new HashMap<>();
        metas.put("name", QueryConditionResolver.FieldMeta.<SmsTemplateDO>builder()
                .column(SmsTemplateDO::getName).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("code", QueryConditionResolver.FieldMeta.<SmsTemplateDO>builder()
                .column(SmsTemplateDO::getCode).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("content", QueryConditionResolver.FieldMeta.<SmsTemplateDO>builder()
                .column(SmsTemplateDO::getContent).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("channelId", QueryConditionResolver.FieldMeta.<SmsTemplateDO>builder()
                .column(SmsTemplateDO::getChannelId).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("type", QueryConditionResolver.FieldMeta.<SmsTemplateDO>builder()
                .column(SmsTemplateDO::getType).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("status", QueryConditionResolver.FieldMeta.<SmsTemplateDO>builder()
                .column(SmsTemplateDO::getStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<SmsTemplateDO>builder()
                .column(SmsTemplateDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    private static void applyQueryConditions(LambdaQueryWrapperX<SmsTemplateDO> query, String keyword,
                                             List<SmsTemplateQueryConditionVO> conditions,
                                             Map<String, QueryConditionResolver.FieldMeta<SmsTemplateDO>> metas) {
        QueryConditionResolver.applyKeyword(query, keyword, metas);
        if (CollUtil.isNotEmpty(conditions)) {
            List<QueryConditionResolver.QueryCondition> resolverConditions = conditions.stream()
                    .map(vo -> QueryConditionResolver.QueryCondition.builder()
                            .field(vo.getField()).op(vo.getOp())
                            .value(vo.getValue()).value2(vo.getValue2()).build())
                    .collect(Collectors.toList());
            QueryConditionResolver.applyConditions(query, resolverConditions, metas);
        }
    }

    default Long selectCountByChannelId(Long channelId) {
        return selectCount(SmsTemplateDO::getChannelId, channelId);
    }

    default List<SmsTemplateDO> selectListByStatus(Integer status) {
        return selectList(SmsTemplateDO::getStatus, status);
    }

}
