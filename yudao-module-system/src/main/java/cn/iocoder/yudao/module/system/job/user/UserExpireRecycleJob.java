package cn.iocoder.yudao.module.system.job.user;

import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 用户到期回收 Job（G-U01）：每小时扫描 expire_time 早于当前时间且启用中的账号，置为停用并清理 token。
 *
 * 过期账号被停用后，启用操作会校验 expire_time > now，防止 Job 下周期循环停用（评审 7）。
 *
 * @author tms
 */
@Component
@Slf4j
public class UserExpireRecycleJob implements JobHandler {

    @Resource
    private AdminUserService userService;

    @Override
    @TenantIgnore // system_users 租户隔离，回收需跨全部租户扫描
    public String execute(String param) {
        int count = userService.disableExpiredUsers();
        log.info("[execute][用户到期回收停用 ({}) 个]", count);
        return String.format("用户到期回收停用 %s 个", count);
    }

}
