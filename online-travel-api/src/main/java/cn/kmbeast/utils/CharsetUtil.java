package cn.kmbeast.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * 字符集转换工具类
 * 用于处理不同字符集之间的转换
 */
public class CharsetUtil {

    private static final Logger log = LoggerFactory.getLogger(CharsetUtil.class);

    /**
     * 将UTF-8字符串转换为GBK字符串
     *
     * @param utf8Str UTF-8编码的字符串
     * @return GBK编码的字符串
     */
    public static String utf8ToGbk(String utf8Str) {
        if (utf8Str == null) {
            return null;
        }
        try {
            byte[] utf8Bytes = utf8Str.getBytes(StandardCharsets.UTF_8);
            return new String(utf8Bytes, "GBK");
        } catch (UnsupportedEncodingException e) {
            log.error("字符集转换异常：UTF-8 to GBK", e);
            return utf8Str;
        }
    }

    /**
     * 将GBK字符串转换为UTF-8字符串
     *
     * @param gbkStr GBK编码的字符串
     * @return UTF-8编码的字符串
     */
    public static String gbkToUtf8(String gbkStr) {
        if (gbkStr == null) {
            return null;
        }
        try {
            byte[] gbkBytes = gbkStr.getBytes("GBK");
            return new String(gbkBytes, StandardCharsets.UTF_8);
        } catch (UnsupportedEncodingException e) {
            log.error("字符集转换异常：GBK to UTF-8", e);
            return gbkStr;
        }
    }

    /**
     * 检测字符串的编码
     *
     * @param str 要检测的字符串
     * @return 字符串的编码
     */
    public static String detectCharset(String str) {
        if (str == null) {
            return "UNKNOWN";
        }
        
        String[] charsets = {"UTF-8", "GBK", "GB2312", "ISO-8859-1"};
        for (String charset : charsets) {
            try {
                byte[] bytes = str.getBytes(charset);
                String newStr = new String(bytes, charset);
                if (newStr.equals(str)) {
                    return charset;
                }
            } catch (UnsupportedEncodingException e) {
                // 忽略不支持的编码
            }
        }
        
        return "UNKNOWN";
    }
} 