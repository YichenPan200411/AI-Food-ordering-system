package com.itheima.rag;

import doc.DishDocument;
import lombok.Data;

import java.util.List;

/**
 * RAG 响应体
 * 包含 LLM 生成的自然语言回答 + 支撑该回答的检索到的菜品列表
 */
@Data
public class RagResponse {

    /** LLM 生成的自然语言回答 */
    private String answer;

    /** 从 Elasticsearch 检索到的相关菜品（作为 context 传给 LLM） */
    private List<DishDocument> retrievedDishes;

    /** 本次使用的模型名称，方便前端展示 */
    private String modelUsed;

    /** token 使用量（可选，方便监控成本） */
    private Integer tokensUsed;
}
