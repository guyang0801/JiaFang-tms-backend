package cn.iocoder.yudao.module.system.util;

import java.util.regex.Pattern;

/**
 * 手机号脱敏工具（REQ-083，规则集中一处：138****5678）
 *
 * 导出/展示侧统一调用，禁在业务代码散落正则。
 */
public final class PhoneMaskUtils {

    private PhoneMaskUtils() {
    }

    /** 大陆手机号：11 位，1 开头第二位 3-9 */
    private static final Pattern PHONE_PATTERN = Pattern.compile("(?<!\\d)(1[3-9]\\d)\\d{4}(\\d{4})(?!\\d)");

    /**
     * 文本中的手机号脱敏为 138****5678 形态；非手机号内容原样返回
     */
    public static String maskPhone(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return PHONE_PATTERN.matcher(text).replaceAll("$1****$2");
    }

}
