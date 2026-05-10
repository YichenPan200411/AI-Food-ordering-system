package com.itheima.rag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动时自动全量同步菜品到 Elasticsearch
 *
 * 实现 ApplicationRunner 接口，Spring Boot 启动完成后自动执行。
 * 保证每次重启后 ES 索引与 MySQL 数据一致。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EsSyncStartupRunner implements ApplicationRunner {

    private final EsSyncService esSyncService;

    @Override
    public void run(ApplicationArguments args) {
        log.info("[EsSync] 应用启动，开始初始化 Elasticsearch 菜品索引...");
        try {
            int count = esSyncService.syncAll();
            log.info("[EsSync] 索引初始化完成，共同步 {} 条菜品", count);
        } catch (Exception e) {
            // 同步失败不阻断应用启动，仅打印警告
            log.warn("[EsSync] 索引初始化失败（ES 可能未启动），RAG 检索功能暂不可用: {}", e.getMessage());
        }
    }
}
