package cn.iocoder.yudao.module.system.dal.mysql.user;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.carrieraccount.CarrierAccountPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 承运商账号专用 Mapper：与 AdminUserMapper 同表，但只承载 account_type=2 的菜单查询。
 * 角色筛选由 Service 取并集后以 userIds 进入分页 SQL（分页前过滤，COUNT 同条件）。
 */
@Mapper
public interface CarrierAccountMapper extends BaseMapperX<AdminUserDO> {

    int CARRIER_ACCOUNT_TYPE = 2;

    /**
     * 承运商字段补写：显式 set 允许把 expireTime 清空（updateById 默认忽略 null，无法恢复「长期有效」）。
     * 租户条件由 TenantBaseDO 拦截器追加，此处显式过滤逻辑删行。
     */
    default int updateCarrierAccountFields(Long userId, String carrierName, LocalDateTime expireTime,
                                           boolean includeAccountType) {
        LambdaUpdateWrapper<AdminUserDO> update = new LambdaUpdateWrapper<AdminUserDO>()
                .eq(AdminUserDO::getId, userId)
                .eq(AdminUserDO::getDeleted, false)
                .set(AdminUserDO::getCarrierName, carrierName)
                .set(AdminUserDO::getExpireTime, expireTime);
        if (includeAccountType) {
            update.set(AdminUserDO::getAccountType, CARRIER_ACCOUNT_TYPE);
        }
        return update(update);
    }

    default PageResult<AdminUserDO> selectCarrierAccountPage(CarrierAccountPageReqVO reqVO, Collection<Long> userIds) {
        LambdaQueryWrapperX<AdminUserDO> query = new LambdaQueryWrapperX<AdminUserDO>()
                .eq(AdminUserDO::getAccountType, CARRIER_ACCOUNT_TYPE)
                .likeIfPresent(AdminUserDO::getUsername, reqVO.getUsername())
                .likeIfPresent(AdminUserDO::getNickname, reqVO.getNickname())
                .likeIfPresent(AdminUserDO::getMobile, reqVO.getMobile())
                .likeIfPresent(AdminUserDO::getCarrierName, reqVO.getCarrierName())
                .eqIfPresent(AdminUserDO::getStatus, reqVO.getStatus())
                .eqIfPresent(AdminUserDO::getLockStatus, reqVO.getLockStatus())
                .betweenIfPresent(AdminUserDO::getCreateTime, reqVO.getCreateTime())
                .betweenIfPresent(AdminUserDO::getExpireTime, reqVO.getExpireTime())
                .inIfPresent(AdminUserDO::getId, userIds);
        // 结构化条件与多关键字统一走公共解析器；字段白名单由本菜单声明，越界字段被忽略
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
        return selectPage(reqVO, query.orderByDesc(AdminUserDO::getId));
    }

    /**
     * 高级搜索字段白名单：username/nickname/mobile 同时作为多关键字匹配列；
     * 同时兼容契约列名的 snake_case 写法（映射到同一物理列，不放宽字段范围）。
     */
    private static Map<String, QueryConditionResolver.FieldMeta<AdminUserDO>> fieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<AdminUserDO>> metas = new HashMap<>();
        QueryConditionResolver.FieldMeta<AdminUserDO> username = QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getUsername).type(QueryConditionResolver.FieldType.STRING).keyword(true).build();
        QueryConditionResolver.FieldMeta<AdminUserDO> nickname = QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getNickname).type(QueryConditionResolver.FieldType.STRING).keyword(true).build();
        QueryConditionResolver.FieldMeta<AdminUserDO> mobile = QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getMobile).type(QueryConditionResolver.FieldType.STRING).keyword(true).build();
        QueryConditionResolver.FieldMeta<AdminUserDO> carrierName = QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getCarrierName).type(QueryConditionResolver.FieldType.STRING).build();
        QueryConditionResolver.FieldMeta<AdminUserDO> status = QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getStatus).type(QueryConditionResolver.FieldType.NUMBER).build();
        QueryConditionResolver.FieldMeta<AdminUserDO> lockStatus = QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getLockStatus).type(QueryConditionResolver.FieldType.NUMBER).build();
        QueryConditionResolver.FieldMeta<AdminUserDO> createTime = QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getCreateTime).type(QueryConditionResolver.FieldType.DATE).build();
        QueryConditionResolver.FieldMeta<AdminUserDO> expireTime = QueryConditionResolver.FieldMeta.<AdminUserDO>builder()
                .column(AdminUserDO::getExpireTime).type(QueryConditionResolver.FieldType.DATE).build();
        metas.put("username", username);
        metas.put("nickname", nickname);
        metas.put("mobile", mobile);
        metas.put("carrierName", carrierName);
        metas.put("carrier_name", carrierName);
        metas.put("status", status);
        metas.put("lockStatus", lockStatus);
        metas.put("lock_status", lockStatus);
        metas.put("createTime", createTime);
        metas.put("create_time", createTime);
        metas.put("expireTime", expireTime);
        metas.put("expire_time", expireTime);
        return metas;
    }

}
