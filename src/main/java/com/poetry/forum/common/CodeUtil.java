package com.poetry.forum.common;

import cn.hutool.core.util.RandomUtil;

/**
 * 验证码工具类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
public class CodeUtil {

    /**
     * 生成6位数字验证码
     *
     * @return 验证码
     */
    public static String generateSmsCode() {
        return RandomUtil.randomNumbers(6);
    }

    /**
     * 生成指定长度的数字验证码
     *
     * @param length 长度
     * @return 验证码
     */
    public static String generateCode(int length) {
        return RandomUtil.randomNumbers(length);
    }

    /**
     * 验证验证码格式
     *
     * @param code 验证码
     * @return true-格式正确 false-格式错误
     */
    public static boolean isValidSmsCode(String code) {
        if (code == null || code.length() != 6) {
            return false;
        }
        return code.matches("\\d{6}");
    }
}