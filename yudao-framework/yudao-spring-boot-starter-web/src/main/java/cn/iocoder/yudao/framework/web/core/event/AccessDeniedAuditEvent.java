package cn.iocoder.yudao.framework.web.core.event;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 越权访问审计事件（G-LOG-02）
 *
 * 由 {@link cn.iocoder.yudao.framework.web.core.handler.GlobalExceptionHandler} 在捕获
 * AccessDeniedException 时发布，业务模块可监听该事件落操作日志留痕。
 *
 * @author 芋道源码
 */
@Data
public class AccessDeniedAuditEvent {

    /**
     * 登录用户编号（未登录时为 null，监听方可自行决定是否留痕）
     */
    private Long userId;

    /**
     * 用户类型
     *
     * 关联 {@link cn.iocoder.yudao.framework.common.enums.UserTypeEnum}
     */
    private Integer userType;

    /**
     * 请求地址
     */
    private String requestUrl;

    /**
     * 请求方法
     */
    private String requestMethod;

    /**
     * 用户 IP
     */
    private String userIp;

    /**
     * User-Agent
     */
    private String userAgent;

    /**
     * 发生时间
     */
    private LocalDateTime createTime;

}
