package com.itheima.rag;

import doc.DishDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * RAG 编排服务（Orchestrator）
 *
 * 这是 RAG 流水线的核心，负责将三个步骤串联：
 *
 *   用户问题
 *      ↓
 *   [1. Retrieve]  →  DishRetrieverService  →  ES 全文检索
 *      ↓
 *   [2. Augment]   →  RagPromptBuilder      →  上下文注入 Prompt
 *      ↓
 *   [3. Generate]  →  LlmService            →  LLM 生成回答
 *      ↓
 *   结构化响应（回答 + 检索到的菜品）
 *
 * 简历描述建议：
 * "设计并实现了基于 Elasticsearch + OpenAI 的 RAG（检索增强生成）系统，
 *  实现菜品智能问答功能。系统采用 Retrieve-Augment-Generate 三阶段架构，
 *  通过 BoolQuery 多字段加权检索（name^3/description^2/tags^1.5）召回相关
 *  菜品，注入结构化 Prompt 后调用 LLM 生成自然语言推荐，有效减少模型幻觉。"
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RagService {

    private final DishRetrieverService retrieverService;
    private final RagPromptBuilder promptBuilder;
    private final LlmService llmService;

    /**
     * 执行完整的 RAG 流水线
     *
     * @param request 包含用户问题和 topK 参数
     * @return 包含 LLM 回答和检索到的菜品列表
     */
    public RagResponse chat(RagRequest request) {
        String query = request.getQuery();
        int topK = request.getTopK() != null ? request.getTopK() : 5;

        log.info("[RAG] 开始处理 query='{}'", query);
        long startTime = System.currentTimeMillis();

        // ============ Step 1: Retrieve ============
        // 从 Elasticsearch 检索与 query 最相关的菜品
        List<DishDocument> retrievedDishes = retrieverService.retrieve(query, topK);
        log.info("[RAG] Step1 Retrieve 完成，命中 {} 条", retrievedDishes.size());

        // ============ Step 2: Augment (Prompt Construction) ============
        // 将检索结果注入 prompt，构建带上下文的提示词
        String systemPrompt = RagPromptBuilder.SYSTEM_PROMPT;
        String userPrompt = promptBuilder.buildUserPrompt(query, retrievedDishes);
        log.debug("[RAG] Step2 Prompt 构建完成，user_prompt 长度={}", userPrompt.length());

        // ============ Step 3: Generate ============
        // 调用 LLM 生成最终回答
        LlmService.LlmResult llmResult = llmService.generate(systemPrompt, userPrompt);
        log.info("[RAG] Step3 Generate 完成，tokens={}", llmResult.tokensUsed);

        long elapsed = System.currentTimeMillis() - startTime;
        log.info("[RAG] 整体耗时 {}ms", elapsed);

        // ============ 组装响应 ============
        RagResponse response = new RagResponse();
        response.setAnswer(llmResult.content);
        response.setRetrievedDishes(retrievedDishes);
        response.setModelUsed(llmResult.modelName);
        response.setTokensUsed(llmResult.tokensUsed);

        return response;
    }
}
