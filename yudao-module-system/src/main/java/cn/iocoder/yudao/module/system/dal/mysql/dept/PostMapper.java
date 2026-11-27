package cn.iocoder.yudao.module.system.dal.mysql.dept;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.post.PostPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dept.PostDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface PostMapper extends BaseMapperX<PostDO> {

    default List<PostDO> selectList(Collection<Long> ids, Collection<Integer> statuses) {
        return selectList(new LambdaQueryWrapperX<PostDO>()
                .inIfPresent(PostDO::getId, ids)
                .inIfPresent(PostDO::getStatus, statuses));
    }

    default PageResult<PostDO> selectPage(PostPageReqVO reqVO) {
        LambdaQueryWrapperX<PostDO> query = new LambdaQueryWrapperX<PostDO>()
                .likeIfPresent(PostDO::getCode, reqVO.getCode())
                .likeIfPresent(PostDO::getName, reqVO.getName())
                .eqIfPresent(PostDO::getStatus, reqVO.getStatus());
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        Map<String, QueryConditionResolver.FieldMeta<PostDO>> metas = fieldMetas();
        QueryConditionResolver.applyKeyword(query, reqVO.getKeyword(), metas);
        if (CollUtil.isNotEmpty(reqVO.getConditions())) {
            List<QueryConditionResolver.QueryCondition> conditions = reqVO.getConditions().stream()
                    .map(vo -> QueryConditionResolver.QueryCondition.builder()
                            .field(vo.getField()).op(vo.getOp())
                            .value(vo.getValue()).value2(vo.getValue2()).build())
                    .collect(Collectors.toList());
            QueryConditionResolver.applyConditions(query, conditions, metas);
        }
        return selectPage(reqVO, query
                .orderByDesc(PostDO::getId));
    }

    /** 高级搜索字段白名单：name/code 同时作为多关键字匹配列（与契约 in_search 同源字段一致） */
    private static Map<String, QueryConditionResolver.FieldMeta<PostDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<PostDO>> metas = new HashMap<>();
        metas.put("name", QueryConditionResolver.FieldMeta.<PostDO>builder()
                .column(PostDO::getName).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("code", QueryConditionResolver.FieldMeta.<PostDO>builder()
                .column(PostDO::getCode).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("status", QueryConditionResolver.FieldMeta.<PostDO>builder()
                .column(PostDO::getStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<PostDO>builder()
                .column(PostDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    default PostDO selectByName(String name) {
        return selectOne(PostDO::getName, name);
    }

    default PostDO selectByCode(String code) {
        return selectOne(PostDO::getCode, code);
    }

}
