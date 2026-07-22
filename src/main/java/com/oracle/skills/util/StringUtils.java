package com.oracle.skills.util;

public class StringUtils {

    private StringUtils() {
    }

    /**
     * 限制字符串长度
     */
    public static String limit(String text,
                               int max) {

        if (text == null) {
            return "";
        }

        if (text.length() <= max) {
            return text;
        }

        return text.substring(0, max);

    }

    /**
     * 空字符串
     */
    public static boolean isBlank(String str) {

        return str == null ||
                str.trim().isEmpty();

    }

}