package cn.iocoder.yudao.module.system.service.logger;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.biz.system.logger.dto.OperateLogCreateReqDTO;
import cn.iocoder.yudao.framework.common.util.monitor.TracerUtils;
import cn.iocoder.yudao.framework.web.core.event.AccessDeniedAuditEvent;
import cn.iocoder.yudao.module.system.enums.LogRecordConstants;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * 越权访问审计监听器（G-LOG-02）
 *
 * 监听 framework web starter 发布的 {@link AccessDeniedAuditEvent}，
 * 将 @PreAuthorize 拦截的越权访问落操作日志留痕（type=权限拦截 subType=auth_denied）。
 *
 * 注意：未登录（userId 为空）的拦截不落库，避免匿名扫描污染审计数据。
 *
 * @author 芋道源码
 */
@Service
@Slf4j
public class AccessDeniedAuditListener {

    @Resource
    private OperateLogService operateLogService;

    @EventListener
    public void onAccessDenied(AccessDeniedAuditEvent event) {
        if (event.getUserId() == null) {
            return;
        }
        try {
            OperateLogCreateReqDTO reqDTO = new OperateLogCreateReqDTO();
            reqDTO.setTraceId(TracerUtils.getTraceId());
            reqDTO.setUserId(event.getUserId());
            reqDTO.setUserType(event.getUserType());
            reqDTO.setType(LogRecordConstants.SYSTEM_AUDIT_TYPE);
            reqDTO.setSubType(LogRecordConstants.SYSTEM_AUDIT_AUTH_DENIED_SUB_TYPE);
            reqDTO.setBizId(event.getUserId()); // 越权行为无业务对象，以操作人编号作为业务编号
            reqDTO.setAction(StrUtil.format(LogRecordConstants.SYSTEM_AUDIT_AUTH_DENIED_ACTION,
                    event.getRequestUrl()));
            reqDTO.setRequestMethod(event.getRequestMethod());
            reqDTO.setRequestUrl(event.getRequestUrl());
            reqDTO.setUserIp(event.getUserIp());
            reqDTO.setUserAgent(event.getUserAgent());
            operateLogService.createOperateLog(reqDTO);
        } catch (Throwable ex) {
            log.error("[onAccessDenied][越权留痕失败 event({})]", event, ex);
        }
    }

}
