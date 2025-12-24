package io.sxw.mcp.controller;

import io.sxw.common.api.R;
import io.sxw.mcp.dto.McpCallDTO;
import io.sxw.mcp.mcp.McpRegistry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "MCP服务", description = "模型上下文协议(MCP)服务管理接口")
@RestController
@RequestMapping("/mcp")
@RequiredArgsConstructor
public class McpController {
    private final McpRegistry registry;

    @Operation(summary = "获取MCP服务元数据", description = "列出所有已注册的MCP服务及其实现信息")
    @GetMapping("/meta")
    public R<?> meta() {
        return R.ok(registry.meta());
    }

    @Operation(summary = "调用MCP服务", description = "统一调用指定的MCP服务，支持传递参数")
    @PostMapping("/call")
    public R<?> call(@Valid @RequestBody McpCallDTO dto) {
        var svc = registry.get(dto.getName());
        if (svc == null) return R.fail("服务不存在: " + dto.getName());
        var result = svc.call(dto.getParams() == null ? java.util.Map.of() : dto.getParams());
        return R.ok(result);
    }
}