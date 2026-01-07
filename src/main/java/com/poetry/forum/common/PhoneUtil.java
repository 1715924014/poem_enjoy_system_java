package com.poetry.forum.common;

/**
 * 手机号工具类
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
public class PhoneUtil {

    /**
     * 手机号正则表达式
     */
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";

    /**
     * 验证手机号格式
     *
     * @param phone 手机号
     * @return true-格式正确 false-格式错误
     */
    public static boolean isValid(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return phone.matches(PHONE_REGEX);
    }

    /**
     * 手机号脱敏处理
     * 例如: 13800138000 -> 138****8000
     *
     * @param phone 手机号
     * @return 脱敏后的手机号
     */
    public static String mask(String phone) {
        if (!isValid(phone)) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 提取手机号归属地(简化版)
     *
     * @param phone 手机号
     * @return 归属地
     */
    public static String getLocation(String phone) {
        if (!isValid(phone)) {
            return "未知";
        }
        // 这里可以根据前7位查询真实的归属地数据库
        // 简化实现,只返回前3位对应的运营商
        String prefix = phone.substring(0, 3);
        switch (prefix) {
            case "130":
            case "131":
            case "132":
            case "133":
            case "134":
            case "135":
            case "136":
            case "137":
            case "138":
            case "139":
                return "中国联通";
            case "150":
            case "151":
            case "152":
            case "153":
            case "155":
            case "156":
            case "157":
            case "158":
            case "159":
                return "中国移动";
            case "180":
            case "181":
            case "182":
            case "183":
            case "184":
            case "185":
            case "186":
            case "187":
            case "188":
            case "189":
                return "中国电信";
            default:
                return "未知运营商";
        }
    }
}