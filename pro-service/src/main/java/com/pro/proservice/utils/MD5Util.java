package com.pro.proservice.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5 加密工具类
 */
public class MD5Util {

    /**
     * MD5 加密
     * @param str 需要加密的字符串
     * @return 加密后的字符串（32位小写）
     */
    public static String encrypt(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }

        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(str.getBytes());

            // 将字节数组转换为十六进制字符串
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                String hex = Integer.toHexString(b & 0xFF);
                if (hex.length() == 1) {
                    sb.append("0");
                }
                sb.append(hex);
            }
            return sb.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }

    /**
     * 加盐 MD5 加密（更安全）
     * @param str 需要加密的字符串
     * @param salt 盐值
     * @return 加密后的字符串
     */
    public static String encryptWithSalt(String str, String salt) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        // 将密码和盐值组合后再加密
        return encrypt(str + salt);
    }

    /**
     * 验证密码
     * @param inputPassword 用户输入的密码（明文）
     * @param encryptedPassword 数据库中存储的密码（加密后）
     * @return 是否匹配
     */
    public static boolean verify(String inputPassword, String encryptedPassword) {
        if (inputPassword == null || encryptedPassword == null) {
            return false;
        }
        return encrypt(inputPassword).equals(encryptedPassword);
    }
}