package cn.iocoder.yudao.module.system.dal.mysql.mail;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.mail.vo.account.MailAccountPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.mail.vo.account.MailAccountQueryConditionVO;
import cn.iocoder.yudao.module.system.dal.dataobject.mail.MailAccountDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface MailAccountMapper extends BaseMapperX<MailAccountDO> {

    default PageResult<MailAccountDO> selectPage(MailAccountPageReqVO pageReqVO) {
        LambdaQueryWrapperX<MailAccountDO> query = new LambdaQueryWrapperX<MailAccountDO>()
                .likeIfPresent(MailAccountDO::getMail, pageReqVO.getMail())
                .likeIfPresent(MailAccountDO::getUsername , pageReqVO.getUsername());
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        applyQueryConditions(query, pageReqVO.getKeyword(), pageReqVO.getConditions(), fieldMetas());
        return selectPage(pageReqVO, query.orderByDesc(MailAccountDO::getId));
    }

    /** 邮箱账号高级搜索字段白名单：mail/username 同时作为多关键字匹配列 */
    private static Map<String, QueryConditionResolver.FieldMeta<MailAccountDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<MailAccountDO>> metas = new HashMap<>();
        metas.put("mail", QueryConditionResolver.FieldMeta.<MailAccountDO>builder()
                .column(MailAccountDO::getMail).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("username", QueryConditionResolver.FieldMeta.<MailAccountDO>builder()
                .column(MailAccountDO::getUsername).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<MailAccountDO>builder()
                .column(MailAccountDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    private static void applyQueryConditions(LambdaQueryWrapperX<MailAccountDO> query, String keyword,
                                             List<MailAccountQueryConditionVO> conditions,
                                             Map<String, QueryConditionResolver.FieldMeta<MailAccountDO>> metas) {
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
