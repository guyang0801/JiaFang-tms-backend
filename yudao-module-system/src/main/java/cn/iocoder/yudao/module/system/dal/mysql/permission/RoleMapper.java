package cn.iocoder.yudao.module.system.dal.mysql.permission;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.permission.vo.role.RolePageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.RoleDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.lang.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface RoleMapper extends BaseMapperX<RoleDO> {

    default PageResult<RoleDO> selectPage(RolePageReqVO reqVO) {
        LambdaQueryWrapperX<RoleDO> query = new LambdaQueryWrapperX<RoleDO>()
                .likeIfPresent(RoleDO::getName, reqVO.getName())
                // 角色标识精确匹配（PRD AT-01/契约 in_search 口径）
                .eqIfPresent(RoleDO::getCode, reqVO.getCode())
                .eqIfPresent(RoleDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(RoleDO::getCreateTime, reqVO.getCreateTime());
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        Map<String, QueryConditionResolver.FieldMeta<RoleDO>> metas = fieldMetas();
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
                .orderByAsc(RoleDO::getSort));
    }

    /** 高级搜索字段白名单：name 同时作为多关键字匹配列（与契约 in_search 同源字段一致；code 精确、type/status 枚举、createTime 日期） */
    private static Map<String, QueryConditionResolver.FieldMeta<RoleDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<RoleDO>> metas = new HashMap<>();
        metas.put("name", QueryConditionResolver.FieldMeta.<RoleDO>builder()
                .column(RoleDO::getName).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("code", QueryConditionResolver.FieldMeta.<RoleDO>builder()
                .column(RoleDO::getCode).type(QueryConditionResolver.FieldType.STRING).build());
        metas.put("type", QueryConditionResolver.FieldMeta.<RoleDO>builder()
                .column(RoleDO::getType).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("status", QueryConditionResolver.FieldMeta.<RoleDO>builder()
                .column(RoleDO::getStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<RoleDO>builder()
                .column(RoleDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    default RoleDO selectByName(String name) {
        return selectOne(RoleDO::getName, name);
    }

    default RoleDO selectByCode(String code) {
        return selectOne(RoleDO::getCode, code);
    }

    default List<RoleDO> selectListByStatus(@Nullable Collection<Integer> statuses) {
        return selectList(RoleDO::getStatus, statuses);
    }

}
