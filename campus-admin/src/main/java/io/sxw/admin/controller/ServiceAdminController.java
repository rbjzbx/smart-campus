package io.sxw.admin.controller;

import io.sxw.admin.service.McpMonitorService;
import io.sxw.common.api.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "MCP服务监控", description = "MCP服务监控接口")
@RestController
@RequestMapping("/admin/mcp")
@RequiredArgsConstructor
public class ServiceAdminController {
    private final McpMonitorService svc;

    @Operation(summary = "获取MCP服务统计信息", description = "获取指定MCP服务的运行统计信息")
    @GetMapping("/stat")
    public R<?> stat(@RequestParam String name) {
        return R.ok(svc.stat(name));
    }
}