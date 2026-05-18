package com.ruoyi.common.redis.utils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 物流单号生成工具类
 *
 * 规则：
 * WLD + yyyyMMddHHmmss + 4位流水号
 *
 * 示例：
 * WLD202605121430150001
 */
public class RepairLogisticsOrderNoUtils {

    /**
     * 单号前缀：物流单
     */
    private static final String PREFIX = "WLD";

    /**
     * 时间格式
     */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 日期格式
     */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private RepairLogisticsOrderNoUtils() {
    }

    /**
     * 生成物流单号
     *
     * 使用 Redis 原子递增，保证多实例下唯一
     */
    public static String generateOrderNo() {
        LocalDateTime now = LocalDateTime.now();
        String timeStr = now.format(TIME_FORMATTER);
        String dayStr = now.format(DATE_FORMATTER);

        // 每天一个自增 key
        String redisKey = "repair_logistics:no:" + dayStr;

        long seq = RedisUtils.incrAtomicValue(redisKey);

        // 第一次生成时顺便设置过期时间，避免 redis key 永久堆积
        if (seq == 1) {
            RedisUtils.expire(redisKey, Duration.ofDays(2));
        }

        if (seq > 9999) {
            throw new IllegalStateException("当天物流单号生成次数过多，请稍后重试");
        }

        return PREFIX + timeStr + String.format("%04d", seq);
    }
}

// ## Key Decisions
// - 完全参照 ReturnNoticeNoUtils 实现，保持模块内代码风格一致
// - 前缀 PREFIX = "WLD"，Redis key 为 "repair_logistics:no:" + dayStr，与任务上下文要求一致
// - 时间格式 yyyyMMddHHmmss，日期格式 yyyyMMdd，流水号 4 位（0001-9999）
// - 首次生成（seq==1）时设置 2 天过期，避免 Redis key 永久堆积
// - 流水号超过 9999 时抛 IllegalStateException
// - 构造方法私有化，防止实例化
// - 集成约定：依赖 RedisUtils.incrAtomicValue() 和 RedisUtils.expire() 已在 ruoyi-common-redis 模块中存在
