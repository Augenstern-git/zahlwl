package cn.kmbeast.utils;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 订单号生成器
 * 生成格式：年月日时分秒+4位随机数
 */
@Component
public class OrderNoGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Random RANDOM = new Random();
    private static final AtomicInteger SEQUENCE = new AtomicInteger(1000);

    /**
     * 生成订单号
     * 
     * @return 订单号
     */
    public String generate() {
        // 获取当前时间
        String dateTime = LocalDateTime.now().format(FORMATTER);
        
        // 获取序列号，如果超过9999则重置为1000
        int sequence = SEQUENCE.getAndIncrement();
        if (sequence > 9999) {
            SEQUENCE.set(1000);
            sequence = 1000;
        }
        
        // 生成4位随机数
        int random = RANDOM.nextInt(9000) + 1000;
        
        // 组合订单号
        return dateTime + sequence + random;
    }
} 