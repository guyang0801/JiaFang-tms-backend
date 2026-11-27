package cn.iocoder.yudao.module.system.dal.mysql.mail;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.mail.vo.template.MailTemplatePageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.mail.vo.template.MailTemplateQueryConditionVO;
import cn.iocoder.yudao.module.system.dal.dataobject.mail.MailTemplateDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface MailTemplateMapper extends BaseMapperX<MailTemplateDO> {

    default PageResult<MailTemplateDO> selectPage(MailTemplatePageReqVO pageReqVO){
        LambdaQueryWrapperX<MailTemplateDO> query = new LambdaQueryWrapperX<MailTemplateDO>()
                .eqIfPresent(MailTemplateDO::getStatus, pageReqVO.getStatus())
                .likeIfPresent(MailTemplateDO::getCode, pageReqVO.getCode())
                .likeIfPresent(MailTemplateDO::getName, pageReqVO.getName())
                .eqIfPresent(MailTemplateDO::getAccountId, pageReqVO.getAccountId())
                .betweenIfPresent(MailTemplateDO::getCreateTime, pageReqVO.getCreateTime());
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        applyQueryConditions(query, pageReqVO.getKeyword(), pageReqVO.getConditions(), fieldMetas());
        return selectPage(pageReqVO, query.orderByDesc(MailTemplateDO::getId));
    }

    /** 邮件模版高级搜索字段白名单：name/code/title/content 同时作为多关键字匹配列 */
    private static Map<String, QueryConditionResolver.FieldMeta<MailTemplateDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<MailTemplateDO>> metas = new HashMap<>();
        metas.put("name", QueryConditionResolver.FieldMeta.<MailTemplateDO>builder()
                .column(MailTemplateDO::getName).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("code", QueryConditionResolver.FieldMeta.<MailTemplateDO>builder()
                .column(MailTemplateDO::getCode).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("title", QueryConditionResolver.FieldMeta.<MailTemplateDO>builder()
                .column(MailTemplateDO::getTitle).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("content", QueryConditionResolver.FieldMeta.<MailTemplateDO>builder()
                .column(MailTemplateDO::getContent).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("accountId", QueryConditionResolver.FieldMeta.<MailTemplateDO>builder()
                .column(MailTemplateDO::getAccountId).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("status", QueryConditionResolver.FieldMeta.<MailTemplateDO>builder()
                .column(MailTemplateDO::getStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<MailTemplateDO>builder()
                .column(MailTemplateDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    private static void applyQueryConditions(LambdaQueryWrapperX<MailTemplateDO> query, String keyword,
                                             List<MailTemplateQueryConditionVO> conditions,
                                             Map<String, QueryConditionResolver.FieldMeta<MailTemplateDO>> metas) {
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

    default Long selectCountByAccountId(Long accountId) {
        return selectCount(MailTemplateDO::getAccountId, accountId);
    }

    default MailTemplateDO selectByCode(String code) {
        return selectOne(MailTemplateDO::getCode, code);
    }

    default List<MailTemplateDO> selectListByStatus(Integer status) {
        return selectList(MailTemplateDO::getStatus, status);
    }

}
