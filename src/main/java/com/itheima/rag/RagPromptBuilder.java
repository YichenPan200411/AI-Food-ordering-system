package com.itheima.rag;

import doc.DishDocument;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG Prompt 构建器
 *
 * 职责：将检索到的菜品文档（context）和用户问题（query）组装成
 * 发送给 LLM 的 prompt。
 *
 * 简历亮点：
 * - 采用结构化 System Prompt + User Prompt 分离设计
 * - Context stuffing：将检索文档序列化为结构化文本注入 prompt
 * - 支持 "grounding"：要求 LLM 只基于提供的上下文回答，减少幻觉
 */
@Component
public class RagPromptBuilder {

    /**
     * 系统提示词：定义 LLM 的角色和行为约束
     */
    public static final String SYSTEM_PROMPT =
            "你是瑞吉外卖的智能点餐助手「小吉」。\n" +
            "你的职责是根据用户需求，从给定的菜品信息中推荐最合适的菜品，并给出理由。\n\n" +
            "【重要规则】\n" +
            "1. 只能基于【菜品上下文】中提供的信息回答，不要编造不存在的菜品。\n" +
            "2. 如果菜品上下文中没有符合条件的菜品，请诚实告知用户。\n" +
            "3. 回答要友好、简洁，适当使用 emoji 增加亲切感。\n" +
            "4. 推荐时说明菜品名称、特点和推荐原因。";

    /**
     * 将检索到的菜品列表 + 用户问题拼装为完整的 user prompt
     *
     * @param query          用户原始问题
     * @param retrievedDishes 从 ES 检索到的相关菜品
     * @return 注入了上下文的完整 prompt
     */
    public String buildUserPrompt(String query, List<DishDocument> retrievedDishes) {
        String context = buildContext(retrievedDishes);

        return "【菜品上下文】\n" +
               context +
               "\n\n【用户问题】\n" +
               query +
               "\n\n请根据以上菜品信息回答用户的问题：";
    }

    /**
     * 将菜品文档列表序列化为结构化文本（context stuffing）
     */
    private String buildContext(List<DishDocument> dishes) {
        if (dishes == null || dishes.isEmpty()) {
            return "（暂无相关菜品信息）";
        }

        return dishes.stream()
                .map(dish -> {
                    StringBuilder sb = new StringBuilder();
                    sb.append("---\n");
                    sb.append("菜品ID: ").append(dish.getId()).append("\n");
                    sb.append("名称: ").append(dish.getName()).append("\n");
                    if (dish.getDescription() != null && !dish.getDescription().isEmpty()) {
                        sb.append("描述: ").append(dish.getDescription()).append("\n");
                    }
                    if (dish.getTags() != null && !dish.getTags().isEmpty()) {
                        sb.append("标签: ").append(dish.getTags()).append("\n");
                    }
                    if (dish.getSpicyLevel() != null) {
                        sb.append("辣度: ").append(spicyLevelToText(dish.getSpicyLevel())).append("\n");
                    }
                    return sb.toString();
                })
                .collect(Collectors.joining("\n"));
    }

    private String spicyLevelToText(int level) {
        switch (level) {
            case 0: return "不辣";
            case 1: return "微辣 🌶";
            case 2: return "中辣 🌶🌶";
            case 3: return "重辣 🌶🌶🌶";
            default: return "未知";
        }
    }
}
