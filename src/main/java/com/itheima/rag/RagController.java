package com.itheima.rag;

import com.itheima.common.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * RAG 智能问答 Controller
 *
 * 提供两个端点：
 *   POST /rag/chat   - 完整 RAG 流水线（检索 + LLM 生成）
 *   GET  /rag/search - 纯检索（不调用 LLM，用于调试/展示检索效果）
 */
@Slf4j
@RestController
@RequestMapping("/rag")
@RequiredArgsConstructor
public class RagController {

    private final RagService ragService;
    private final DishRetrieverService retrieverService;

    /**
     * 智能问答接口（完整 RAG）
     *
     * 示例请求：
     * POST /rag/chat
     * {
     *   "query": "推荐几道适合怕辣的朋友吃的菜",
     *   "topK": 5
     * }
     *
     * 示例响应：
     * {
     *   "code": 1,
     *   "data": {
     *     "answer": "为您推荐以下不辣菜品：...",
     *     "retrievedDishes": [...],
     *     "modelUsed": "gpt-3.5-turbo",
     *     "tokensUsed": 423
     *   }
     * }
     */
    @PostMapping("/chat")
    public R<RagResponse> chat(@RequestBody RagRequest request) {
        if (request.getQuery() == null || request.getQuery().trim().isEmpty()) {
            return R.error("查询内容不能为空");
        }
        log.info("[RagController] 收到 RAG 请求: query='{}'", request.getQuery());
        RagResponse response = ragService.chat(request);
        return R.success(response);
    }

    /**
     * 纯检索接口（不调用 LLM）
     * 用于调试检索效果，或前端展示「相关菜品」
     *
     * 示例：GET /rag/search?q=麻辣&topK=5
     */
    @GetMapping("/search")
    public R<?> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "5") int topK) {
        return R.success(retrieverService.retrieve(q, topK));
    }
}
