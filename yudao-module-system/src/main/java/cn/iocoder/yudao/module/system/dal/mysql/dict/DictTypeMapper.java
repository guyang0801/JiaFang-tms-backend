package cn.iocoder.yudao.module.system.dal.mysql.dict;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.dict.vo.type.DictTypePageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dict.DictTypeDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface DictTypeMapper extends BaseMapperX<DictTypeDO> {

    default PageResult<DictTypeDO> selectPage(DictTypePageReqVO reqVO) {
        LambdaQueryWrapperX<DictTypeDO> query = new LambdaQueryWrapperX<DictTypeDO>()
                .likeIfPresent(DictTypeDO::getName, reqVO.getName())
                .likeIfPresent(DictTypeDO::getType, reqVO.getType())
                .eqIfPresent(DictTypeDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(DictTypeDO::getCreateTime, reqVO.getCreateTime());
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        Map<String, QueryConditionResolver.FieldMeta<DictTypeDO>> metas = fieldMetas();
        QueryConditionResolver.applyKeyword(query, reqVO.getKeyword(), metas);
        if (reqVO.getConditions() != null && !reqVO.getConditions().isEmpty()) {
            List<QueryConditionResolver.QueryCondition> conditions = reqVO.getConditions().stream()
                    .map(vo -> QueryConditionResolver.QueryCondition.builder()
                            .field(vo.getField()).op(vo.getOp())
                            .value(vo.getValue()).value2(vo.getValue2()).build())
                    .collect(Collectors.toList());
            QueryConditionResolver.applyConditions(query, conditions, metas);
        }
        return selectPage(reqVO, query.orderByDesc(DictTypeDO::getId));
    }

    /** 高级搜索字段白名单：name/type 同时作为多关键字匹配列（与契约 in_search 同源字段一致） */
    private static Map<String, QueryConditionResolver.FieldMeta<DictTypeDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<DictTypeDO>> metas = new HashMap<>();
        metas.put("name", QueryConditionResolver.FieldMeta.<DictTypeDO>builder()
                .column(DictTypeDO::getName).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("type", QueryConditionResolver.FieldMeta.<DictTypeDO>builder()
                .column(DictTypeDO::getType).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("status", QueryConditionResolver.FieldMeta.<DictTypeDO>builder()
                .column(DictTypeDO::getStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<DictTypeDO>builder()
                .column(DictTypeDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    default DictTypeDO selectByType(String type) {
        return selectOne(DictTypeDO::getType, type);
    }

    default DictTypeDO selectByName(String name) {
        return selectOne(DictTypeDO::getName, name);
    }

    @Update("UPDATE system_dict_type SET deleted = 1, deleted_time = #{deletedTime} WHERE id = #{id}")
    void updateToDelete(@Param("id") Long id, @Param("deletedTime") LocalDateTime deletedTime);

}
