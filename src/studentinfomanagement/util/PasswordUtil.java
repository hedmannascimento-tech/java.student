package studentinfomanagement.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 密码工具类：把明文密码转换为 SHA-256 摘要后再保存或比对，
 * 这样数据库里看不到明文密码，比直接存 123456 更安全。
 */
public class PasswordUtil {

    private PasswordUtil() {
    }

    /**
     * 计算字符串的 SHA-256 摘要，返回 64 位十六进制字符串。
     * 例如 "123456" 计算结果是：
     * 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
     */
    public static String sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                // b & 0xff 是把 byte 转成 0~255 的非负数，再格式化成两位十六进制
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败：" + e.getMessage(), e);
        }
    }
}
