package com.itheima.rag;

import com.itheima.common.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ES 索引管理接口（仅管理员使用）
 *
 * POST /admin/es/sync  - 手动触发全量同步
 */
@Slf4j
@RestController
@RequestMapping("/admin/es")
@RequiredArgsConstructor
public class EsSyncController {

    private final EsSyncService esSyncService;

    /**
     * 手动触发全量菜品索引同步
     * 生产环境应加权限校验（管理员 token）
     */
    @PostMapping("/sync")
    public R<String> syncAll() {
        int count = esSyncService.syncAll();
        return R.success("全量同步完成，共同步 " + count + " 条菜品");
    }
}
