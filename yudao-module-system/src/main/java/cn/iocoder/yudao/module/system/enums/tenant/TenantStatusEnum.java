package cn.iocoder.yudao.module.system.enums.tenant;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 租户状态（PRD §7：0 待启用 / 1 启用 / 2 停用）
 *
 * 注意：不要复用框架 CommonStatusEnum（0 开启 / 1 关闭），两者编码冲突。
 */
@Getter
@AllArgsConstructor
public enum TenantStatusEnum implements ArrayValuable<Integer> {

    WAIT_ENABLE(0, "待启用"),
    ENABLE(1, "启用"),
    DISABLE(2, "停用");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(TenantStatusEnum::getStatus).toArray(Integer[]::new);

    private final Integer status;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isEnabled(Integer status) {
        return ENABLE.getStatus().equals(status);
    }

}
