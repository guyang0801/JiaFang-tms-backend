package cn.iocoder.yudao.module.system.dal.mysql.sms;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.sms.vo.log.SmsLogPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.sms.vo.log.SmsLogQueryConditionVO;
import cn.iocoder.yudao.module.system.dal.dataobject.sms.SmsLogDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface SmsLogMapper extends BaseMapperX<SmsLogDO> {

    default PageResult<SmsLogDO> selectPage(SmsLogPageReqVO reqVO) {
        LambdaQueryWrapperX<SmsLogDO> query = new LambdaQueryWrapperX<SmsLogDO>()
                .eqIfPresent(SmsLogDO::getChannelId, reqVO.getChannelId())
                .eqIfPresent(SmsLogDO::getTemplateId, reqVO.getTemplateId())
                .likeIfPresent(SmsLogDO::getMobile, reqVO.getMobile())
                .eqIfPresent(SmsLogDO::getSendStatus, reqVO.getSendStatus())
                .betweenIfPresent(SmsLogDO::getSendTime, reqVO.getSendTime())
                .eqIfPresent(SmsLogDO::getReceiveStatus, reqVO.getReceiveStatus())
                .betweenIfPresent(SmsLogDO::getReceiveTime, reqVO.getReceiveTime());
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        applyQueryConditions(query, reqVO.getKeyword(), reqVO.getConditions(), fieldMetas());
        return selectPage(reqVO, query.orderByDesc(SmsLogDO::getId));
    }

    /** 短信日志高级搜索字段白名单：mobile/templateCode/templateContent 同时作为多关键字匹配列（DO 无 templateName 字段，以 templateCode 为准） */
    private static Map<String, QueryConditionResolver.FieldMeta<SmsLogDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<SmsLogDO>> metas = new HashMap<>();
        metas.put("mobile", QueryConditionResolver.FieldMeta.<SmsLogDO>builder()
                .column(SmsLogDO::getMobile).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("templateCode", QueryConditionResolver.FieldMeta.<SmsLogDO>builder()
                .column(SmsLogDO::getTemplateCode).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("templateContent", QueryConditionResolver.FieldMeta.<SmsLogDO>builder()
                .column(SmsLogDO::getTemplateContent).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("sendStatus", QueryConditionResolver.FieldMeta.<SmsLogDO>builder()
                .column(SmsLogDO::getSendStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("receiveStatus", QueryConditionResolver.FieldMeta.<SmsLogDO>builder()
                .column(SmsLogDO::getReceiveStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("channelId", QueryConditionResolver.FieldMeta.<SmsLogDO>builder()
                .column(SmsLogDO::getChannelId).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("sendTime", QueryConditionResolver.FieldMeta.<SmsLogDO>builder()
                .column(SmsLogDO::getSendTime).type(QueryConditionResolver.FieldType.DATE).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<SmsLogDO>builder()
                .column(SmsLogDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    private static void applyQueryConditions(LambdaQueryWrapperX<SmsLogDO> query, String keyword,
                                             List<SmsLogQueryConditionVO> conditions,
                                             Map<String, QueryConditionResolver.FieldMeta<SmsLogDO>> metas) {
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

    default SmsLogDO selectByApiSerialNo(String apiSerialNo) {
        return selectOne(SmsLogDO::getApiSerialNo, apiSerialNo);
    }

}
