package cn.kmbeast.utils;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 密码加密解密工具类
 * 实现双重加密机制：MD5 + AES
 * 1. MD5：用于密码存储，确保密码不可逆
 * 2. AES：用于传输加密，确保传输安全
 * 
 * 密码处理流程：
 * 1. 注册/修改密码时：
 *    - 前端：原始密码 -> MD5加密 -> AES加密 -> 发送到后端
 *    - 后端：接收加密密码 -> AES解密 -> 得到MD5密码 -> 存储到数据库
 * 
 * 2. 登录验证时：
 *    - 前端：原始密码 -> MD5加密 -> AES加密 -> 发送到后端
 *    - 后端：接收加密密码 -> 解密数据库中的密码 -> 比较两个MD5结果
 */
@Component
public class CryptoUtil {

    /**
     * AES加密密钥
     * 从配置文件中读取，确保前后端使用相同的密钥
     */
    @Value("${crypto.aes-key}")
    private String secretKey;

    /**
     * 获取处理后的密钥
     * AES 密钥长度必须是 16、24 或 32 字节
     * 这里统一使用 32 字节（256位）密钥
     * 
     * 处理过程：
     * 1. 使用 SHA-256 对原始密钥进行哈希
     * 2. 将哈希结果进行 Base64 编码
     * 3. 截取前 32 字节作为最终的 AES 密钥
     * 
     * @return 处理后的32字节密钥
     */
    private String getProcessedKey() {
        try {
            // 使用 SHA-256 生成固定长度的密钥
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(secretKey.getBytes(StandardCharsets.UTF_8));
            // 取前32字节作为密钥
            return Base64.encodeBase64String(hash).substring(0, 32);
        } catch (Exception e) {
            throw new RuntimeException("密钥处理失败", e);
        }
    }

    /**
     * AES 加密
     * 使用 ECB 模式和 PKCS5Padding 填充
     * 
     * 加密过程：
     * 1. 获取处理后的密钥
     * 2. 创建 AES 密钥规范
     * 3. 初始化加密器
     * 4. 执行加密
     * 5. 将加密结果进行 Base64 编码
     * 
     * @param data 待加密的数据
     * @return Base64编码的加密结果
     */
    public String encrypt(String data) {
        if (data == null || data.isEmpty()) {
            return "";
        }
        try {
            String processedKey = getProcessedKey();
            SecretKeySpec keySpec = new SecretKeySpec(processedKey.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            byte[] encrypted = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeBase64String(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("加密失败", e);
        }
    }

    /**
     * AES 解密
     * 使用 ECB 模式和 PKCS5Padding 填充
     * 
     * 解密过程：
     * 1. 获取处理后的密钥
     * 2. 创建 AES 密钥规范
     * 3. 初始化解密器
     * 4. Base64 解码加密数据
     * 5. 执行解密
     * 
     * @param encryptedData Base64编码的加密数据
     * @return 解密后的原始数据
     */
    public String decrypt(String encryptedData) {
        if (encryptedData == null || encryptedData.isEmpty()) {
            return "";
        }
        try {
            String processedKey = getProcessedKey();
            SecretKeySpec keySpec = new SecretKeySpec(processedKey.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            byte[] decrypted = cipher.doFinal(Base64.decodeBase64(encryptedData));
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("解密失败", e);
        }
    }

    /**
     * 密码加密（MD5 + AES）
     * 用于注册和修改密码时的密码加密
     * 
     * 加密过程：
     * 1. 使用 MD5 对原始密码进行加密
     * 2. 将 MD5 结果进行 Base64 编码
     * 3. 使用 AES 对 Base64 编码后的 MD5 结果进行加密
     * 
     * 注意：数据库中存储的是 AES 加密后的 MD5 密码
     * 
     * @param password 原始密码
     * @return 双重加密后的密码
     */
    public String encryptPassword(String password) {
        if (password == null || password.isEmpty()) {
            return "";
        }
        try {
            // 1. MD5 加密
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] md5Bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            String md5Password = Base64.encodeBase64String(md5Bytes);
            
            // 2. AES 加密
            return encrypt(md5Password);
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    /**
     * 密码验证
     * 用于登录时的密码验证
     * 
     * 验证过程：
     * 1. 解密数据库中存储的密码（AES解密），得到MD5加密后的密码
     * 2. 对前端传来的密码进行MD5加密
     * 3. 比较两个MD5结果是否相同
     * 
     * 注意：
     * - password 参数是前端传来的密码（已经过MD5+AES加密）
     * - encryptedPassword 参数是数据库中存储的密码
     * 
     * @param password 前端传来的加密密码
     * @param encryptedPassword 数据库中存储的加密密码
     * @return 密码是否匹配
     */
    public boolean verifyPassword(String password, String encryptedPassword) {
        if (password == null || password.isEmpty() || encryptedPassword == null || encryptedPassword.isEmpty()) {
            return false;
        }
        try {
            // 1. 解密存储的密码，得到MD5加密后的密码
            String decryptedPassword = decrypt(encryptedPassword);
            
            // 2. 对前端传来的密码进行MD5加密
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] md5Bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            String md5Password = Base64.encodeBase64String(md5Bytes);
            
            // 3. 比较两个MD5结果
            return decryptedPassword.equals(md5Password);
        } catch (Exception e) {
            throw new RuntimeException("密码验证失败", e);
        }
    }
} 