package com.itheima.rag;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.entity.Dish;
import com.itheima.service.DishService;
import doc.DishDocument;
import doc.DishDocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Elasticsearch 索引同步服务
 *
 * 负责将 MySQL 中的菜品数据同步到 ES，保持检索索引的最新状态。
 *
 * 支持两种同步方式：
 *   1. 全量同步（syncAll）  - 启动时或手动触发，重建整个 dish 索引
 *   2. 单条同步（syncOne）  - 菜品新增/更新时实时同步
 *
 * 简历亮点：
 * - 实现了 MySQL → ES 的双写同步，保证检索数据的一致性
 * - 全量同步可配合 Spring @Scheduled 定期执行，实现准实时索引
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EsSyncService {

    private final DishService dishService;
    private final DishDocumentRepository dishDocumentRepository;

    /**
     * 全量同步：将 MySQL 所有在售菜品同步到 ES
     * 可在应用启动时或通过管理接口手动触发
     */
    public int syncAll() {
        log.info("[EsSync] 开始全量同步菜品到 Elasticsearch...");

        // 只同步在售菜品（status = 1）
        LambdaQueryWrapper<Dish> query = new LambdaQueryWrapper<>();
        query.eq(Dish::getStatus, 1);
        List<Dish> dishes = dishService.list(query);

        List<DishDocument> documents = dishes.stream()
                .map(this::toDocument)
                .collect(Collectors.toList());

        dishDocumentRepository.saveAll(documents);

        log.info("[EsSync] 全量同步完成，共同步 {} 条菜品", documents.size());
        return documents.size();
    }

    /**
     * 单条同步：新增或更新单个菜品时调用
     */
    public void syncOne(Dish dish) {
        DishDocument doc = toDocument(dish);
        dishDocumentRepository.save(doc);
        log.info("[EsSync] 菜品 [{}] 已同步到 ES", dish.getName());
    }

    /**
     * 删除 ES 中的菜品文档（菜品下架时调用）
     */
    public void deleteOne(Long dishId) {
        dishDocumentRepository.deleteById(dishId);
        log.info("[EsSync] 菜品 ID={} 已从 ES 删除", dishId);
    }

    /**
     * Dish 实体 → DishDocument 转换
     * DishDocument 是专为 ES 索引优化的轻量视图，不含价格等敏感字段
     */
    private DishDocument toDocument(Dish dish) {
        DishDocument doc = new DishDocument();
        doc.setId(dish.getId());
        doc.setName(dish.getName());
        doc.setDescription(dish.getDescription());
        doc.setTags(dish.getTags());
        doc.setSpicyLevel(dish.getSpicyLevel());
        return doc;
    }
}
