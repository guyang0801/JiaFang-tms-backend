package cn.iocoder.yudao.module.system.service.common;

import java.util.function.BiConsumer;

/**
 * 记录状态变更服务（后端公共能力）
 *
 * 只负责“校验 + 更新 + 交给调用方审计”；业务错误码、状态机语义由调用方传入。
 */
public final class RecordStatusService {

    private RecordStatusService() {
    }

    public static <T> void updateStatus(Long id,
                                        Integer status,
                                        StatusGuard<T> statusGuard,
                                        BiConsumer<Long, Integer> updater) {
        statusGuard.validate(id, status);
        updater.accept(id, status);
    }

    @FunctionalInterface
    public interface StatusGuard<T> {
        void validate(Long id, Integer status);
    }

}
