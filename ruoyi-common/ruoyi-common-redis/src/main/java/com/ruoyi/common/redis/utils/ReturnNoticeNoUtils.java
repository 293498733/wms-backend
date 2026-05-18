package com.ruoyi.common.redis.utils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 返回通知单号生成工具类
 *
 * 规则：
 * FHTZD + yyyyMMddHHmmss + 4位流水号
 *
 * 示例：
 * FHTZD202605111430150001
 */
public class ReturnNoticeNoUtils {

    /**
     * 单号前缀：返修回通知单（区别于 FXTZD 返修通知单）
     */
    private static final String PREFIX = "FHTZD";

    /**
     * 时间格式
     */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 日期格式
     */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private ReturnNoticeNoUtils() {
    }

    /**
     * 生成返回通知单号
     *
     * 使用 Redis 原子递增，保证多实例下唯一
     */
    public static String generateNoticeNo() {
        LocalDateTime now = LocalDateTime.now();
        String timeStr = now.format(TIME_FORMATTER);
        String dayStr = now.format(DATE_FORMATTER);

        // 每天一个自增 key
        String redisKey = "return_notice:no:" + dayStr;

        long seq = RedisUtils.incrAtomicValue(redisKey);

        // 第一次生成时顺便设置过期时间，避免 redis key 永久堆积
        if (seq == 1) {
            RedisUtils.expire(redisKey, Duration.ofDays(2));
        }

        if (seq > 9999) {
            throw new IllegalStateException("当天返回通知单号生成次数过多，请稍后重试");
        }

        return PREFIX + timeStr + String.format("%04d", seq);
    }
}
