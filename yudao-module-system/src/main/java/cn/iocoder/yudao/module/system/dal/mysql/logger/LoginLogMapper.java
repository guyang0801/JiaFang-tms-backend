package cn.iocoder.yudao.module.system.dal.mysql.logger;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.logger.vo.loginlog.LoginLogPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.logger.LoginLogDO;
import cn.iocoder.yudao.module.system.enums.logger.LoginResultEnum;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.Map;

@Mapper
public interface LoginLogMapper extends BaseMapperX<LoginLogDO> {

    default PageResult<LoginLogDO> selectPage(LoginLogPageReqVO reqVO) {
        LambdaQueryWrapperX<LoginLogDO> query = new LambdaQueryWrapperX<LoginLogDO>()
                .likeIfPresent(LoginLogDO::getUserIp, reqVO.getUserIp())
                .likeIfPresent(LoginLogDO::getUsername, reqVO.getUsername())
                .betweenIfPresent(LoginLogDO::getCreateTime, reqVO.getCreateTime());
        if (Boolean.TRUE.equals(reqVO.getStatus())) {
            query.eq(LoginLogDO::getResult, LoginResultEnum.SUCCESS.getResult());
        } else if (Boolean.FALSE.equals(reqVO.getStatus())) {
            query.gt(LoginLogDO::getResult, LoginResultEnum.SUCCESS.getResult());
        }
        // TnSearch 关键字多列匹配走后端公共能力：白名单见 keywordFieldMetas，原生平铺条件不动
        QueryConditionResolver.applyKeyword(query, reqVO.getKeyword(), keywordFieldMetas());
        query.orderByDesc(LoginLogDO::getId); // 降序
        return selectPage(reqVO, query);
    }

    /** 关键字匹配列白名单：username/userIp */
    static Map<String, QueryConditionResolver.FieldMeta<LoginLogDO>> keywordFieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<LoginLogDO>> metas = new HashMap<>();
        metas.put("username", QueryConditionResolver.FieldMeta.<LoginLogDO>builder()
                .column(LoginLogDO::getUsername).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("userIp", QueryConditionResolver.FieldMeta.<LoginLogDO>builder()
                .column(LoginLogDO::getUserIp).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        return metas;
    }

}
