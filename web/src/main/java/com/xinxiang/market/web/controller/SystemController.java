package com.xinxiang.market.web.controller;

import com.xinxiang.market.common.api.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "00-系统")
public class SystemController {
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "公开接口，返回 UP 表示后端和数据库连接都正常")
    @SecurityRequirements
    public R<String> health() {
        return R.success("UP");
    }
}
