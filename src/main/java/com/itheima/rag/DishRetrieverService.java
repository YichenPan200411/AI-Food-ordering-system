package com.itheima.rag;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.entity.Dish;
import com.itheima.service.DishService;
import doc.DishDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DishRetrieverService {

    private final DishService dishService;

    public List<DishDocument> retrieve(String query, int topK) {
        log.info("[RAG-Retriever] query='{}', topK={}", query, topK);

        // 用 MySQL LIKE 查询替代 ES，匹配名称、描述、标签
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dish::getStatus, 1)  // 只查在售
                .and(w -> w
                        .like(Dish::getName, query)
                        .or().like(Dish::getDescription, query)
                        .or().like(Dish::getTags, query)
                )
                .last("LIMIT " + topK);

        List<Dish> dishes = dishService.list(wrapper);

        // 如果 LIKE 没查到，就返回前 topK 条兜底
        if (dishes.isEmpty()) {
            log.info("[RAG-Retriever] LIKE 未命中，返回默认菜品兜底");
            LambdaQueryWrapper<Dish> fallback = new LambdaQueryWrapper<>();
            fallback.eq(Dish::getStatus, 1).last("LIMIT " + topK);
            dishes = dishService.list(fallback);
        }

        List<DishDocument> results = dishes.stream()
                .map(this::toDocument)
                .collect(Collectors.toList());

        log.info("[RAG-Retriever] 检索到 {} 条菜品", results.size());
        return results;
    }

    public List<DishDocument> retrieveByName(String keyword) {
        return retrieve(keyword, 10);
    }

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