package com.itheima.rag;

import lombok.Data;

/**
 * RAG 聊天请求体
 * 用于接收用户的自然语言查询
 */
@Data
public class RagRequest {

    /**
     * 用户的自然语言问题
     * 例如：「推荐适合辣食爱好者的菜品」、「有没有适合素食者的套餐」
     */
    private String query;

    /**
     * 检索的最大菜品数量，默认 5
     */
    private Integer topK = 5;
}
