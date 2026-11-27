package cn.iocoder.yudao.module.system.dal.mysql.logger;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.api.logger.dto.OperateLogPageReqDTO;
import cn.iocoder.yudao.module.system.controller.admin.logger.vo.operatelog.OperateLogPageReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.logger.OperateLogDO;
import cn.iocoder.yudao.module.system.service.common.QueryConditionResolver;
import org.apache.ibatis.annotations.Mapper;

import java.util.HashMap;
import java.util.Map;

@Mapper
public interface OperateLogMapper extends BaseMapperX<OperateLogDO> {

    default PageResult<OperateLogDO> selectPage(OperateLogPageReqVO pageReqDTO) {
        LambdaQueryWrapperX<OperateLogDO> query = new LambdaQueryWrapperX<OperateLogDO>()
                .eqIfPresent(OperateLogDO::getUserId, pageReqDTO.getUserId())
                .eqIfPresent(OperateLogDO::getBizId, pageReqDTO.getBizId())
                .likeIfPresent(OperateLogDO::getType, pageReqDTO.getType())
                .likeIfPresent(OperateLogDO::getSubType, pageReqDTO.getSubType())
                .likeIfPresent(OperateLogDO::getAction, pageReqDTO.getAction())
                .betweenIfPresent(OperateLogDO::getCreateTime, pageReqDTO.getCreateTime());
        // TnSearch 关键字多列匹配走后端公共能力：白名单见 keywordFieldMetas，原生平铺条件不动
        QueryConditionResolver.applyKeyword(query, pageReqDTO.getKeyword(), keywordFieldMetas());
        query.orderByDesc(OperateLogDO::getId);
        return selectPage(pageReqDTO, query);
    }

    default PageResult<OperateLogDO> selectPage(OperateLogPageReqDTO pageReqDTO) {
        return selectPage(pageReqDTO, new LambdaQueryWrapperX<OperateLogDO>()
                .eqIfPresent(OperateLogDO::getType, pageReqDTO.getType())
                .eqIfPresent(OperateLogDO::getBizId, pageReqDTO.getBizId())
                .eqIfPresent(OperateLogDO::getUserId, pageReqDTO.getUserId())
                .orderByDesc(OperateLogDO::getId));
    }

    /** 关键字匹配列白名单：type/subType/action（userId/bizId 为精确数字语义，不进 keyword） */
    static Map<String, QueryConditionResolver.FieldMeta<OperateLogDO>> keywordFieldMetas() {
        Map<String, QueryConditionResolver.FieldMeta<OperateLogDO>> metas = new HashMap<>();
        metas.put("type", QueryConditionResolver.FieldMeta.<OperateLogDO>builder()
                .column(OperateLogDO::getType).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("subType", QueryConditionResolver.FieldMeta.<OperateLogDO>builder()
                .column(OperateLogDO::getSubType).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        metas.put("action", QueryConditionResolver.FieldMeta.<OperateLogDO>builder()
                .column(OperateLogDO::getAction).type(QueryConditionResolver.FieldType.STRING).keyword(true).build());
        return metas;
    }

}
