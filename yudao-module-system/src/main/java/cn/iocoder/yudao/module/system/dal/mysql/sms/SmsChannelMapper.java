package cn.iocoder.yudao.module.system.dal.mysql.sms;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.sms.vo.channel.SmsChannelPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.sms.vo.channel.SmsChannelQueryConditionVO;
import cn.iocoder.yudao.module.system.dal.dataobject.sms.SmsChannelDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface SmsChannelMapper extends BaseMapperX<SmsChannelDO> {

    default PageResult<SmsChannelDO> selectPage(SmsChannelPageReqVO reqVO) {
        LambdaQueryWrapperX<SmsChannelDO> query = new LambdaQueryWrapperX<SmsChannelDO>()
                .likeIfPresent(SmsChannelDO::getSignature, reqVO.getSignature())
                .eqIfPresent(SmsChannelDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(SmsChannelDO::getCreateTime, reqVO.getCreateTime());
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        applyQueryConditions(query, reqVO.getKeyword(), reqVO.getConditions(), fieldMetas());
        return selectPage(reqVO, query.orderByDesc(SmsChannelDO::getId));
    }

    /** 短信渠道高级搜索字段白名单：signature 同时作为多关键字匹配列 */
    private static Map<String, QueryConditionResolver.FieldMeta<SmsChannelDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<SmsChannelDO>> metas = new HashMap<>();
        metas.put("signature", QueryConditionResolver.FieldMeta.<SmsChannelDO>builder()
                .column(SmsChannelDO::getSignature).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("code", QueryConditionResolver.FieldMeta.<SmsChannelDO>builder()
                .column(SmsChannelDO::getCode).type(QueryConditionResolver.FieldType.STRING).build());
        metas.put("status", QueryConditionResolver.FieldMeta.<SmsChannelDO>builder()
                .column(SmsChannelDO::getStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<SmsChannelDO>builder()
                .column(SmsChannelDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    private static void applyQueryConditions(LambdaQueryWrapperX<SmsChannelDO> query, String keyword,
                                             List<SmsChannelQueryConditionVO> conditions,
                                             Map<String, QueryConditionResolver.FieldMeta<SmsChannelDO>> metas) {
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

    default SmsChannelDO selectByCode(String code) {
        return selectOne(SmsChannelDO::getCode, code);
    }

}
