package cn.iocoder.yudao.module.system.dal.mysql.dept;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.organization.OrganizationPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dept.DeptDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 组织管理 Mapper：操作 DeptDO（system_dept 表），不复用、不修改芋道原生 DeptMapper。
 * 租户隔离由 TenantBaseDO + 租户拦截器自动完成，所有查询无需手写租户条件。
 */
@Mapper
public interface OrganizationMapper extends BaseMapperX<DeptDO> {

    default PageResult<DeptDO> selectPage(OrganizationPageReqVO reqVO, Collection<Long> scopeIds) {
        LambdaQueryWrapperX<DeptDO> query = new LambdaQueryWrapperX<>();
        // 左树选中节点：仅返回该节点子树范围数据（右表联动）
        if (CollUtil.isNotEmpty(scopeIds)) {
            query.in(DeptDO::getId, scopeIds);
        }
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        Map<String, QueryConditionResolver.FieldMeta<DeptDO>> metas = fieldMetas();
        QueryConditionResolver.applyKeyword(query, reqVO.getKeyword(), metas);
        if (CollUtil.isNotEmpty(reqVO.getConditions())) {
            List<QueryConditionResolver.QueryCondition> conditions = reqVO.getConditions().stream()
                    .map(vo -> QueryConditionResolver.QueryCondition.builder()
                            .field(vo.getField()).op(vo.getOp())
                            .value(vo.getValue()).value2(vo.getValue2()).build())
                    .collect(Collectors.toList());
            // depth 不落库（父链计算），不在 SQL 白名单内，由 Service 内存过滤，此处自然忽略
            QueryConditionResolver.applyConditions(query, conditions, metas);
        }
        // 排序固定：同级展示顺序升序，再按 id 稳定排序
        return selectPage(reqVO, query
                .orderByAsc(DeptDO::getSort)
                .orderByAsc(DeptDO::getId));
    }

    /**
     * 高级搜索字段白名单：name/code 同时作为多关键字匹配列；
     * depth 为计算字段不进 SQL 白名单（由 Service 内存过滤），禁前端字段直驱 SQL 列。
     */
    private static Map<String, QueryConditionResolver.FieldMeta<DeptDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<DeptDO>> metas = new HashMap<>();
        metas.put("name", QueryConditionResolver.FieldMeta.<DeptDO>builder()
                .column(DeptDO::getName).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("code", QueryConditionResolver.FieldMeta.<DeptDO>builder()
                .column(DeptDO::getCode).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("leader", QueryConditionResolver.FieldMeta.<DeptDO>builder()
                .column(DeptDO::getLeader).type(QueryConditionResolver.FieldType.STRING).build());
        metas.put("remark", QueryConditionResolver.FieldMeta.<DeptDO>builder()
                .column(DeptDO::getRemark).type(QueryConditionResolver.FieldType.STRING).build());
        metas.put("status", QueryConditionResolver.FieldMeta.<DeptDO>builder()
                .column(DeptDO::getStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        return metas;
    }

    default List<DeptDO> selectListAll() {
        return selectList(new LambdaQueryWrapperX<DeptDO>()
                .orderByAsc(DeptDO::getSort)
                .orderByAsc(DeptDO::getId));
    }

    /** 根组织：parentId=0 的行（存量芋道种子数据可能存在多行顶级部门，取第一条判存在即可，禁 selectOne 多行炸接口） */
    default DeptDO selectRoot() {
        List<DeptDO> roots = selectList(new LambdaQueryWrapper<DeptDO>()
                .eq(DeptDO::getParentId, DeptDO.PARENT_ID_ROOT)
                .last("LIMIT 1"));
        return roots.isEmpty() ? null : roots.get(0);
    }

    default List<DeptDO> selectListByParentId(Long parentId) {
        return selectList(DeptDO::getParentId, parentId);
    }

    /** 逻辑删除数据也参与唯一校验：编码删除不回收，软删后重建同编码必须被拦截（租户条件由拦截器自动追加） */
    @Select("SELECT id FROM system_dept WHERE code = #{code} LIMIT 1")
    Long selectIdByCodeIncludingDeleted(String code);

    /** 逻辑删除数据也参与唯一校验：同级（同 parentId）名称唯一，含软删行 */
    @Select("SELECT id FROM system_dept WHERE name = #{name} AND parent_id = #{parentId} LIMIT 1")
    Long selectIdByNameAndParentIncludingDeleted(String name, Long parentId);

    /** 按编码取存活父节点（导入用）：软删/停用的父节点不允许挂载 */
    default DeptDO selectLiveByCode(String code) {
        return selectOne(new LambdaQueryWrapperX<DeptDO>().eq(DeptDO::getCode, code));
    }

}
