package cn.iocoder.yudao.module.system.service.common;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 结构化查询条件解析器（后端公共能力）
 *
 * 只负责把白名单内的字段条件安全地落到 LambdaQueryWrapper；
 * 字段白名单、错误码、业务语义由调用方传入，禁止在公共方法里写死。
 */
public final class QueryConditionResolver {

    private QueryConditionResolver() {
    }

    public static <T> void apply(LambdaQueryWrapper<T> query,
                                 String keyword,
                                 List<QueryCondition> conditions,
                                 Map<String, FieldMeta<T>> fieldMetas) {
        applyKeyword(query, keyword, fieldMetas);
        applyConditions(query, conditions, fieldMetas);
    }

    public static <T> void applyKeyword(LambdaQueryWrapper<T> query,
                                        String keyword,
                                        Map<String, FieldMeta<T>> fieldMetas) {
        if (StrUtil.isBlank(keyword) || CollUtil.isEmpty(fieldMetas)) {
            return;
        }
        List<FieldMeta<T>> keywordColumns = fieldMetas.values().stream()
                .filter(Objects::nonNull)
                .filter(FieldMeta::isKeyword)
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(keywordColumns)) {
            return;
        }
        query.and(wrapper -> {
            for (String raw : keyword.split("[,，]")) {
                String key = raw.trim();
                if (StrUtil.isBlank(key)) {
                    continue;
                }
                wrapper.and(inner -> {
                    for (int i = 0; i < keywordColumns.size(); i++) {
                        SFunction<T, ?> column = keywordColumns.get(i).getColumn();
                        if (i == 0) {
                            inner.like(column, key);
                        } else {
                            inner.or().like(column, key);
                        }
                    }
                });
            }
        });
    }

    public static <T> void applyConditions(LambdaQueryWrapper<T> query,
                                           List<QueryCondition> conditions,
                                           Map<String, FieldMeta<T>> fieldMetas) {
        if (CollUtil.isEmpty(conditions) || CollUtil.isEmpty(fieldMetas)) {
            return;
        }
        conditions.forEach(condition -> applyCondition(query, condition, fieldMetas));
    }

    public static <T> void applyCondition(LambdaQueryWrapper<T> query,
                                          QueryCondition condition,
                                          Map<String, FieldMeta<T>> fieldMetas) {
        if (condition == null || StrUtil.isBlank(condition.getField()) || StrUtil.isBlank(condition.getOp())) {
            return;
        }
        FieldMeta<T> meta = fieldMetas.get(condition.getField());
        if (meta == null) {
            return; // 白名单外一律忽略，杜绝前端拼列注入
        }
        SFunction<T, ?> column = meta.getColumn();
        String op = condition.getOp();
        Object value = convertValue(meta, condition.getValue(), false);
        Object value2 = convertValue(meta, condition.getValue2(), true);
        switch (op) {
            case "eq":
                if (meta.getType() == FieldType.DATE && value != null) {
                    query.between(column, value, convertValue(meta, condition.getValue(), true));
                } else {
                    query.eq(column, value);
                }
                break;
            case "ne": query.ne(column, value); break;
            case "like": query.like(column, value); break;
            case "notLike": query.notLike(column, value); break;
            case "startsWith": query.likeRight(column, value); break;
            case "endsWith": query.like(column, "%" + value); break;
            case "gt": query.gt(column, value); break;
            case "gte": query.ge(column, value); break;
            case "lt": query.lt(column, value); break;
            case "lte": query.le(column, value); break;
            case "between": query.between(column, value, value2); break;
            case "in": query.in(column, valuesOf(meta, condition.getValue())); break;
            case "notIn": query.notIn(column, valuesOf(meta, condition.getValue())); break;
            case "isNull": query.isNull(column); break;
            case "isNotNull": query.isNotNull(column); break;
            default: break;
        }
    }

    private static <T> Object convertValue(FieldMeta<T> meta, Object value, boolean endOfDay) {
        if (value == null || StrUtil.isBlank(String.valueOf(value))) {
            return null;
        }
        if (meta.getType() == FieldType.DATE) {
            LocalDate date = LocalDate.parse(String.valueOf(value).substring(0, 10));
            return endOfDay ? date.atTime(LocalTime.MAX) : date.atStartOfDay();
        }
        if (meta.getType() == FieldType.NUMBER) {
            return Long.valueOf(String.valueOf(value));
        }
        return String.valueOf(value);
    }

    private static <T> List<Object> valuesOf(FieldMeta<T> meta, Object value) {
        List<Object> result = new java.util.ArrayList<>();
        Collection<?> source = value instanceof Collection
                ? (Collection<?>) value
                : Arrays.asList(String.valueOf(value).split("[,，]"));
        for (Object item : source) {
            Object converted = convertValue(meta, item, false);
            if (converted != null) {
                result.add(converted);
            }
        }
        return result;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class QueryCondition {
        private String field;
        private String op;
        private Object value;
        private Object value2;
    }

    @Data
    @Builder
    public static class FieldMeta<T> {
        private SFunction<T, ?> column;
        private FieldType type;
        private boolean keyword;
    }

    public enum FieldType {
        STRING,
        NUMBER,
        DATE
    }

}
