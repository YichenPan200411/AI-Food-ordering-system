package com.itheima.rag;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * LLM 客户端（生成层 - Generator）
 *
 * 通过 OpenAI Chat Completions API（或兼容接口）调用大模型生成回答。
 * 设计为可替换：只需修改 base-url 和 model 即可切换到 DeepSeek、
 * 通义千问、文心一言等任何 OpenAI 兼容接口。
 *
 * 简历亮点：
 * - 实现 RAG 的 Generator 组件，与 Retriever 解耦
 * - 支持 System/User 双角色消息格式（Chat Completions API）
 * - 通过 @Value 外部化配置，支持多模型切换（便于 A/B 测试）
 * - 记录 token 使用量，为成本监控奠定基础
 */
@Slf4j
@Service
public class LlmService {

    @Value("${rag.llm.api-key}")
    private String apiKey;

    @Value("${rag.llm.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    @Value("${rag.llm.model:gpt-3.5-turbo}")
    private String model;

    @Value("${rag.llm.max-tokens:800}")
    private int maxTokens;

    @Value("${rag.llm.temperature:0.7}")
    private double temperature;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 调用 LLM 生成回答
     *
     * @param systemPrompt 系统提示词（定义角色和约束）
     * @param userPrompt   用户消息（包含检索到的 context + 原始问题）
     * @return LLM 生成结果
     */
    public LlmResult generate(String systemPrompt, String userPrompt) {
        log.info("[RAG-Generator] 调用 LLM: model={}, maxTokens={}", model, maxTokens);

        // 构造 messages 数组
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(buildMessage("system", systemPrompt));
        messages.add(buildMessage("user", userPrompt));

        // 构造请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("temperature", temperature);

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    baseUrl + "/chat/completions",
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            return parseResponse(response.getBody());

        } catch (Exception e) {
            log.error("[RAG-Generator] LLM 调用失败: {}", e.getMessage(), e);
            throw new RuntimeException("LLM 服务暂时不可用，请稍后重试", e);
        }
    }

    /**
     * 解析 OpenAI API 响应
     */
    private LlmResult parseResponse(String responseBody) {
        JSONObject json = JSON.parseObject(responseBody);

        // 提取生成的文本
        JSONArray choices = json.getJSONArray("choices");
        String content = choices.getJSONObject(0)
                .getJSONObject("message")
                .getString("content");

        // 提取 token 使用量
        int totalTokens = 0;
        if (json.containsKey("usage")) {
            totalTokens = json.getJSONObject("usage").getIntValue("total_tokens");
        }

        log.info("[RAG-Generator] 生成完成，total_tokens={}", totalTokens);

        return new LlmResult(content, totalTokens, model);
    }

    private Map<String, String> buildMessage(String role, String content) {
        Map<String, String> msg = new HashMap<>();
        msg.put("role", role);
        msg.put("content", content);
        return msg;
    }

    /**
     * LLM 生成结果内部类
     */
    public static class LlmResult {
        public final String content;
        public final int tokensUsed;
        public final String modelName;

        public LlmResult(String content, int tokensUsed, String modelName) {
            this.content = content;
            this.tokensUsed = tokensUsed;
            this.modelName = modelName;
        }
    }
}
