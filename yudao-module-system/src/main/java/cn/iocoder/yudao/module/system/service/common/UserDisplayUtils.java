package cn.iocoder.yudao.module.system.service.common;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 创建人展示工具（后端公共能力）
 *
 * 只负责把 creator 字符串转成展示名；用户数据由调用方批量传入，禁止在工具类里逐行查库。
 */
public final class UserDisplayUtils {

    private UserDisplayUtils() {
    }

    public static <T> void fillCreatorNames(List<T> list,
                                            Function<T, String> creatorGetter,
                                            BiConsumer<T, String> creatorNameSetter,
                                            Map<Long, AdminUserRespDTO> userMap) {
        if (list == null || list.isEmpty()) {
            return;
        }
        for (T item : list) {
            String creator = creatorGetter.apply(item);
            Long userId = parseUserId(creator);
            if (userId != null && userMap != null && userMap.get(userId) != null) {
                creatorNameSetter.accept(item, userMap.get(userId).getNickname());
            } else if (StrUtil.isBlank(creator)) {
                creatorNameSetter.accept(item, "-");
            } else if ("system".equalsIgnoreCase(creator) || "seed".equalsIgnoreCase(creator)) {
                creatorNameSetter.accept(item, "系统");
            } else {
                creatorNameSetter.accept(item, creator);
            }
        }
    }

    public static Long parseUserId(String creator) {
        if (StrUtil.isBlank(creator)) {
            return null;
        }
        try {
            return Long.valueOf(creator);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

}
