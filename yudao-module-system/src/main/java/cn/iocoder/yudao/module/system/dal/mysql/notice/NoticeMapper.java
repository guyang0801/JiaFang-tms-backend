package cn.iocoder.yudao.module.system.dal.mysql.notice;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.notice.vo.NoticePageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.notice.vo.NoticeQueryConditionVO;
import cn.iocoder.yudao.module.system.dal.dataobject.notice.NoticeDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface NoticeMapper extends BaseMapperX<NoticeDO> {

    default PageResult<NoticeDO> selectPage(NoticePageReqVO reqVO) {
        LambdaQueryWrapperX<NoticeDO> query = new LambdaQueryWrapperX<NoticeDO>()
                .likeIfPresent(NoticeDO::getTitle, reqVO.getTitle())
                .eqIfPresent(NoticeDO::getStatus, reqVO.getStatus());
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        applyQueryConditions(query, reqVO.getKeyword(), reqVO.getConditions(), fieldMetas());
        return selectPage(reqVO, query.orderByDesc(NoticeDO::getId));
    }

    /** 通知公告高级搜索字段白名单：title 同时作为多关键字匹配列 */
    private static Map<String, QueryConditionResolver.FieldMeta<NoticeDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<NoticeDO>> metas = new HashMap<>();
        metas.put("title", QueryConditionResolver.FieldMeta.<NoticeDO>builder()
                .column(NoticeDO::getTitle).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("type", QueryConditionResolver.FieldMeta.<NoticeDO>builder()
                .column(NoticeDO::getType).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("status", QueryConditionResolver.FieldMeta.<NoticeDO>builder()
                .column(NoticeDO::getStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<NoticeDO>builder()
                .column(NoticeDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    private static void applyQueryConditions(LambdaQueryWrapperX<NoticeDO> query, String keyword,
                                             List<NoticeQueryConditionVO> conditions,
                                             Map<String, QueryConditionResolver.FieldMeta<NoticeDO>> metas) {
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
