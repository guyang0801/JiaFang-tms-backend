package cn.iocoder.yudao.module.system.dal.mysql.user;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.user.UserPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Mapper
public interface AdminUserMapper extends BaseMapperX<AdminUserDO> {

    default AdminUserDO selectByUsername(String username) {
        return selectOne(AdminUserDO::getUsername, username);
    }

    default AdminUserDO selectByEmail(String email) {
        return selectOne(AdminUserDO::getEmail, email);
    }

    default AdminUserDO selectByMobile(String mobile) {
        return selectOne(AdminUserDO::getMobile, mobile);
    }

    default PageResult<AdminUserDO> selectPage(UserPageReqVO reqVO, Collection<Long> deptIds, Collection<Long> userIds) {
        LambdaQueryWrapperX<AdminUserDO> query = new LambdaQueryWrapperX<AdminUserDO>()
                .likeIfPresent(AdminUserDO::getUsername, reqVO.getUsername())
                .likeIfPresent(AdminUserDO::getNickname, reqVO.getNickname())
                .likeIfPresent(AdminUserDO::getMobile, reqVO.getMobile())
                .eqIfPresent(AdminUserDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(AdminUserDO::getCreateTime, reqVO.getCreateTime())
                .betweenIfPresent(AdminUserDO::getExpireTime, reqVO.getExpireTime())
                .inIfPresent(AdminUserDO::getDeptId, deptIds)
                .inIfPresent(AdminUserDO::getId, userIds);
        // 结构化条件与多关键字统一走后端公共能力：白名单/类型/操作符语义在公共解析器里，菜单只声明字段元数据
        Map<String, QueryConditionResolver.FieldMeta<AdminUserDO>> metas = fieldMetas();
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
                .orderByDesc(AdminUserDO::getId));
    }

    /** 高级搜索字段白名单：username/nickname/mobile 同时作为多关键字匹配列 */
    private static Map<String, QueryConditionResolver.FieldMeta<AdminUserDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<AdminUserDO>> metas = new HashMap<>();
        metas.put("username", QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getUsername).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("nickname", QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getNickname).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("mobile", QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getMobile).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("status", QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getStatus).type(QueryConditionResolver.FieldType.NUMBER).build());
        metas.put("expireTime", QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getExpireTime).type(QueryConditionResolver.FieldType.DATE).build());
        metas.put("createTime", QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build());
        return metas;
    }

    /** 逻辑删除数据也要参与唯一校验：账号删除不回收（G-U03），软删后重建同 username 必须被拦截（评审 1，DEC-017 全局唯一） */
    @Select("SELECT id FROM system_users WHERE username = #{username} LIMIT 1")
    Long selectIdByUsernameIncludingDeleted(String username);

    /** 同上口径的排除自身版本：update 时允许命中本人（含本人已删行即查重放行，由调用方保证语义） */
    @Select("SELECT id FROM system_users WHERE username = #{username} AND id != #{excludeId} LIMIT 1")
    Long selectIdByUsernameIncludingDeletedExcludingId(String username, Long excludeId);

    default List<AdminUserDO> selectListByNickname(String nickname) {
        return selectList(new LambdaQueryWrapperX<AdminUserDO>().like(AdminUserDO::getNickname, nickname));
    }

    default List<AdminUserDO> selectListByStatus(Integer status) {
        return selectListByStatusAndDeptId(status, null);
    }

    default List<AdminUserDO> selectListByStatusAndDeptId(Integer status, Long deptId) {
        return selectList(new LambdaQueryWrapperX<AdminUserDO>()
                .eq(AdminUserDO::getStatus, status)
                .eqIfPresent(AdminUserDO::getDeptId, deptId));
    }

    default List<AdminUserDO> selectListByDeptIds(Collection<Long> deptIds) {
        return selectList(AdminUserDO::getDeptId, deptIds);
    }

    default List<AdminUserDO> selectListByExpiredBeforeAndStatus(LocalDateTime expireTime, Integer status) {
        return selectList(new LambdaQueryWrapperX<AdminUserDO>()
                .lt(AdminUserDO::getExpireTime, expireTime)
                .eq(AdminUserDO::getStatus, status));
    }

}
