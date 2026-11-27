package cn.iocoder.yudao.module.system.dal.mysql.tenant;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.util.MyBatisUtils;
import cn.iocoder.yudao.module.system.controller.admin.tenant.vo.tenant.TenantPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface TenantMapper extends BaseMapperX<TenantDO> {

    default PageResult<TenantDO> selectPage(TenantPageReqVO reqVO) {
        LambdaQueryWrapperX<TenantDO> query = new LambdaQueryWrapperX<TenantDO>()
                .likeIfPresent(TenantDO::getCode, reqVO.getCode())
                .likeIfPresent(TenantDO::getName, reqVO.getName())
                .likeIfPresent(TenantDO::getContactName, reqVO.getContactName())
                .likeIfPresent(TenantDO::getContactMobile, reqVO.getContactMobile())
                .eqIfPresent(TenantDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(TenantDO::getCreateTime, reqVO.getCreateTime());
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        Map<String, QueryConditionResolver.FieldMeta<TenantDO>> metas = fieldMetas();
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
                .orderByDesc(TenantDO::getCreateTime)
                .orderByDesc(TenantDO::getId));
    }

    /** 高级搜索字段白名单：code/name/contactName/contactMobile 同时作为多关键字匹配列 */
    private static Map<String, QueryConditionResolver.FieldMeta<TenantDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<TenantDO>> metas = new HashMap<>();
        metas.put("code", QueryConditionResolver.FieldMeta.<TenantDO>builder()
                .column(TenantDO::getCode).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("name", QueryConditionResolver.FieldMeta.<TenantDO>builder()
                .column(TenantDO::getName).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("contactName", QueryConditionResolver.FieldMeta.<TenantDO>builder()
                .column(TenantDO::getContactName).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("contactMobile", QueryConditionResolver.FieldMeta.<TenantDO>builder()
                .column(TenantDO::getContactMobile).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("packageId", QueryConditionResolver.FieldMeta.<TenantDO>builder()
                .column(TenantDO::getPackageId).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("status", QueryConditionResolver.FieldMeta.<TenantDO>builder()
                .column(TenantDO::getStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("creator", QueryConditionResolver.FieldMeta.<TenantDO>builder()
                .column(TenantDO::getCreator).type(QueryConditionResolver.FieldType.STRING).build());
        metas.put("accountCount", QueryConditionResolver.FieldMeta.<TenantDO>builder()
                .column(TenantDO::getAccountCount).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("expireTime", QueryConditionResolver.FieldMeta.<TenantDO>builder()
                .column(TenantDO::getExpireTime).type(QueryConditionResolver.FieldType.DATE).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<TenantDO>builder()
                .column(TenantDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    default TenantDO selectByName(String name) {
        return selectOne(TenantDO::getName, name);
    }

    default TenantDO selectByCode(String code) {
        return selectOne(TenantDO::getCode, code);
    }

    /** 逻辑删除数据也要参与唯一校验：编码删除不回收，软删后重建同编码必须被拦截 */
    @Select("SELECT id FROM system_tenant WHERE code = #{code} LIMIT 1")
    Long selectIdByCodeIncludingDeleted(String code);

    /** 逻辑删除数据也要参与唯一校验：租户名同口径，避免软删后重建同名称绕过 */
    @Select("SELECT id FROM system_tenant WHERE name = #{name} LIMIT 1")
    Long selectIdByNameIncludingDeleted(String name);

    default List<TenantDO> selectListByWebsite(String website) {
        return selectList(new LambdaQueryWrapperX<TenantDO>()
                .apply(MyBatisUtils.findInSet("websites"), website));
    }

    default Long selectCountByPackageId(Long packageId) {
        return selectCount(TenantDO::getPackageId, packageId);
    }

    default List<TenantDO> selectListByPackageId(Long packageId) {
        return selectList(TenantDO::getPackageId, packageId);
    }

    default List<TenantDO> selectListByStatus(Integer status) {
        return selectList(TenantDO::getStatus, status);
    }

}
