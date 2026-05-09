package com.ruoyi.common.redis.utils;

import com.ruoyi.common.redis.utils.RedisUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 返修通知单号生成工具类
 *
 * 规则：
 * FXTZD + yyyyMMddHHmmss + 4位流水号
 *
 * 示例：
 * FXTZD202604031530450001
 */
public class RepairNoticeNoUtils {

    /**
     * 单号前缀
     */
    private static final String PREFIX = "FXTZD";

    /**
     * 时间格式
     */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 日期格式
     */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private RepairNoticeNoUtils() {
    }

    /**
     * 生成返修通知单号
     *
     * 使用 Redis 原子递增，保证多实例下尽量唯一
     */
    public static String generateNoticeNo() {
        LocalDateTime now = LocalDateTime.now();
        String timeStr = now.format(TIME_FORMATTER);
        String dayStr = now.format(DATE_FORMATTER);

        // 每天一个自增 key
        String redisKey = "repair_notice:no:" + dayStr;

        long seq = RedisUtils.incrAtomicValue(redisKey);

        // 第一次生成时顺便设置过期时间，避免 redis key 永久堆积
        if (seq == 1) {
            RedisUtils.expire(redisKey, Duration.ofDays(2));
        }

        if (seq > 9999) {
            throw new IllegalStateException("当天返修通知单号生成次数过多，请稍后重试");
        }

        return PREFIX + timeStr + String.format("%04d", seq);
    }
}
