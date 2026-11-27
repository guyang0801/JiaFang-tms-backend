package cn.iocoder.yudao.module.system.dal.mysql.mail;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.util.MyBatisUtils;
import cn.iocoder.yudao.module.system.controller.admin.mail.vo.log.MailLogPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.mail.vo.log.MailLogQueryConditionVO;
import cn.iocoder.yudao.module.system.dal.dataobject.mail.MailLogDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface MailLogMapper extends BaseMapperX<MailLogDO> {

    default PageResult<MailLogDO> selectPage(MailLogPageReqVO reqVO) {
        LambdaQueryWrapperX<MailLogDO> query = new LambdaQueryWrapperX<MailLogDO>()
                .eqIfPresent(MailLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MailLogDO::getUserType, reqVO.getUserType())
                .eqIfPresent(MailLogDO::getAccountId, reqVO.getAccountId())
                .eqIfPresent(MailLogDO::getTemplateId, reqVO.getTemplateId())
                .eqIfPresent(MailLogDO::getSendStatus, reqVO.getSendStatus())
                .betweenIfPresent(MailLogDO::getSendTime, reqVO.getSendTime());
        // apply 返回父类 LambdaQueryWrapper，无法参与链式赋值，拆为独立语句
        query.apply(StrUtil.isNotBlank(reqVO.getToMail()),
                MyBatisUtils.findInSet("to_mails"), reqVO.getToMail());
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        applyQueryConditions(query, reqVO.getKeyword(), reqVO.getConditions(), fieldMetas());
        return selectPage(reqVO, query.orderByDesc(MailLogDO::getId));
    }

    /** 邮箱日志高级搜索字段白名单：toMails/templateTitle 同时作为多关键字匹配列（toMails 库内为逗号拼接 varchar，like 可命中子串） */
    private static Map<String, QueryConditionResolver.FieldMeta<MailLogDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<MailLogDO>> metas = new HashMap<>();
        metas.put("toMails", QueryConditionResolver.FieldMeta.<MailLogDO>builder()
                .column(MailLogDO::getToMails).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("templateTitle", QueryConditionResolver.FieldMeta.<MailLogDO>builder()
                .column(MailLogDO::getTemplateTitle).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("sendStatus", QueryConditionResolver.FieldMeta.<MailLogDO>builder()
                .column(MailLogDO::getSendStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("sendTime", QueryConditionResolver.FieldMeta.<MailLogDO>builder()
                .column(MailLogDO::getSendTime).type(QueryConditionResolver.FieldType.DATE).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<MailLogDO>builder()
                .column(MailLogDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    private static void applyQueryConditions(LambdaQueryWrapperX<MailLogDO> query, String keyword,
                                             List<MailLogQueryConditionVO> conditions,
                                             Map<String, QueryConditionResolver.FieldMeta<MailLogDO>> metas) {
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

}
