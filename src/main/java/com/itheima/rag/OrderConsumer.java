package com.itheima.rag;

import com.alibaba.fastjson.JSON;
import com.itheima.entity.Orders;
import com.itheima.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 异步下单消费者
 * 从 Redis 队列中取出订单，写入数据库
 * 实现削峰填谷，提升并发处理能力
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderConsumer {

    private final RedisTemplate redisTemplate;
    private final OrderService orderService;

    private static final String ORDER_QUEUE_KEY = "order:queue";

    /**
     * 每 100ms 从队列取一条订单处理
     */
    @Scheduled(fixedDelay = 100)
    public void processOrder() {
        try {
            String orderJson = (String) redisTemplate.opsForList().rightPop(ORDER_QUEUE_KEY);
            if (orderJson == null) return;

            Orders order = JSON.parseObject(orderJson, Orders.class);
            orderService.save(order);
            log.info("[OrderConsumer] 订单处理成功，orderId={}", order.getId());

        } catch (Exception e) {
            log.error("[OrderConsumer] 订单处理失败: {}", e.getMessage(), e);
        }
    }
}