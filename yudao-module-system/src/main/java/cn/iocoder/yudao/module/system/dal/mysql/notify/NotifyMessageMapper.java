package cn.iocoder.yudao.module.system.dal.mysql.notify;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.notify.vo.message.NotifyMessageMyPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.notify.vo.message.NotifyMessagePageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.notify.vo.message.NotifyMessageQueryConditionVO;
import cn.iocoder.yudao.module.system.dal.dataobject.notify.NotifyMessageDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface NotifyMessageMapper extends BaseMapperX<NotifyMessageDO> {

    default PageResult<NotifyMessageDO> selectPage(NotifyMessagePageReqVO reqVO) {
        LambdaQueryWrapperX<NotifyMessageDO> query = new LambdaQueryWrapperX<NotifyMessageDO>()
                .eqIfPresent(NotifyMessageDO::getUserId, reqVO.getUserId())
                .eqIfPresent(NotifyMessageDO::getUserType, reqVO.getUserType())
                .likeIfPresent(NotifyMessageDO::getTemplateCode, reqVO.getTemplateCode())
                .eqIfPresent(NotifyMessageDO::getTemplateType, reqVO.getTemplateType())
                .betweenIfPresent(NotifyMessageDO::getCreateTime, reqVO.getCreateTime());
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        applyQueryConditions(query, reqVO.getKeyword(), reqVO.getConditions(), fieldMetas());
        return selectPage(reqVO, query.orderByDesc(NotifyMessageDO::getId));
    }

    default PageResult<NotifyMessageDO> selectPage(NotifyMessageMyPageReqVO reqVO, Long userId, Integer userType) {
        LambdaQueryWrapperX<NotifyMessageDO> query = new LambdaQueryWrapperX<NotifyMessageDO>()
                .eqIfPresent(NotifyMessageDO::getReadStatus, reqVO.getReadStatus())
                .betweenIfPresent(NotifyMessageDO::getCreateTime, reqVO.getCreateTime())
                // my-page 安全语义：收件人强制等于登录人，keyword/conditions 只能在此范围内过滤
                .eq(NotifyMessageDO::getUserId, userId)
                .eq(NotifyMessageDO::getUserType, userType);
        applyQueryConditions(query, reqVO.getKeyword(), reqVO.getConditions(), myFieldMetas());
        return selectPage(reqVO, query.orderByDesc(NotifyMessageDO::getId));
    }

    /** 消息记录高级搜索字段白名单：templateCode/templateContent/userId 同时作为多关键字匹配列（与契约 in_search 同源字段一致） */
    private static Map<String, QueryConditionResolver.FieldMeta<NotifyMessageDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<NotifyMessageDO>> metas = new HashMap<>();
        metas.put("userId", QueryConditionResolver.FieldMeta.<NotifyMessageDO>builder()
                .column(NotifyMessageDO::getUserId).type(QueryConditionResolver.FieldType.NUMBER).keyword(true).build());
        metas.put("userType", QueryConditionResolver.FieldMeta.<NotifyMessageDO>builder()
                .column(NotifyMessageDO::getUserType).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("templateCode", QueryConditionResolver.FieldMeta.<NotifyMessageDO>builder()
                .column(NotifyMessageDO::getTemplateCode).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("templateType", QueryConditionResolver.FieldMeta.<NotifyMessageDO>builder()
                .column(NotifyMessageDO::getTemplateType).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<NotifyMessageDO>builder()
                .column(NotifyMessageDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    /** 我的站内信字段白名单：keyword 跨模板编码/消息内容匹配；readStatus 为布尔走 VO 原生参数，不进结构化条件 */
    private static Map<String, QueryConditionResolver.FieldMeta<NotifyMessageDO>> myFieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<NotifyMessageDO>> metas = new HashMap<>();
        metas.put("templateCode", QueryConditionResolver.FieldMeta.<NotifyMessageDO>builder()
                .column(NotifyMessageDO::getTemplateCode).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("templateContent", QueryConditionResolver.FieldMeta.<NotifyMessageDO>builder()
                .column(NotifyMessageDO::getTemplateContent).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<NotifyMessageDO>builder()
                .column(NotifyMessageDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    private static void applyQueryConditions(LambdaQueryWrapperX<NotifyMessageDO> query, String keyword,
                                             List<NotifyMessageQueryConditionVO> conditions,
                                             Map<String, QueryConditionResolver.FieldMeta<NotifyMessageDO>> metas) {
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

    /** 模板删除保护：统计引用过该模板的消息记录数（存在即禁删） */
    default Long selectCountByTemplateIds(Collection<Long> templateIds) {
        LambdaQueryWrapper<NotifyMessageDO> query = Wrappers.<NotifyMessageDO>lambdaQuery()
                .in(NotifyMessageDO::getTemplateId, templateIds);
        return selectCount(query);
    }

    default int updateListRead(Collection<Long> ids, Long userId, Integer userType) {
        return update(new NotifyMessageDO().setReadStatus(true).setReadTime(LocalDateTime.now()),
                new LambdaQueryWrapperX<NotifyMessageDO>()
                        .in(NotifyMessageDO::getId, ids)
                        .eq(NotifyMessageDO::getUserId, userId)
                        .eq(NotifyMessageDO::getUserType, userType)
                        .eq(NotifyMessageDO::getReadStatus, false));
    }

    default int updateListRead(Long userId, Integer userType) {
        return update(new NotifyMessageDO().setReadStatus(true).setReadTime(LocalDateTime.now()),
                new LambdaQueryWrapperX<NotifyMessageDO>()
                        .eq(NotifyMessageDO::getUserId, userId)
                        .eq(NotifyMessageDO::getUserType, userType)
                        .eq(NotifyMessageDO::getReadStatus, false));
    }

    default List<NotifyMessageDO> selectUnreadListByUserIdAndUserType(Long userId, Integer userType, Integer size) {
        return selectListLimitN(new LambdaQueryWrapperX<NotifyMessageDO>()
                .eq(NotifyMessageDO::getUserId, userId)
                .eq(NotifyMessageDO::getUserType, userType)
                .eq(NotifyMessageDO::getReadStatus, false)
                .orderByDesc(NotifyMessageDO::getId), size);
    }

    default Long selectUnreadCountByUserIdAndUserType(Long userId, Integer userType) {
        return selectCount(new LambdaQueryWrapperX<NotifyMessageDO>()
                .eq(NotifyMessageDO::getReadStatus, false)
                .eq(NotifyMessageDO::getUserId, userId)
                .eq(NotifyMessageDO::getUserType, userType));
    }

}
