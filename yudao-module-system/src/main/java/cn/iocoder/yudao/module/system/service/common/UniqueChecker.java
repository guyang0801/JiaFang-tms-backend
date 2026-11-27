package cn.iocoder.yudao.module.system.service.common;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

import java.util.function.BiPredicate;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;

/**
 * 唯一性校验器（后端公共能力）
 *
 * 只负责“存在性判断 + 抛错”；查询范围、错误码、字段语义由调用方传入。
 */
public final class UniqueChecker {

    private UniqueChecker() {
    }

    public static void check(String field,
                             Object value,
                             Long excludeId,
                             ErrorCode errorCode,
                             UniqueScope scope,
                             BiPredicate<String, Object> exists) {
        if (value == null) {
            return;
        }
        if (scope == UniqueScope.ALL_LOGICAL_ROWS) {
            if (exists.test(field, value)) {
                throw exception(errorCode, value);
            }
            return;
        }
        if (exists.test(field, value)) {
            throw exception(errorCode, value);
        }
    }

    public enum UniqueScope {
        ACTIVE_ONLY,
        ALL_LOGICAL_ROWS
    }

}
