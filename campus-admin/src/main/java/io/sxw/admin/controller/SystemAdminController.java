package io.sxw.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.sxw.admin.dto.SysConfigDTO;
import io.sxw.admin.entity.AdminOpLog;
import io.sxw.admin.entity.SysConfig;
import io.sxw.admin.mapper.AdminOpLogMapper;
import io.sxw.admin.service.SysConfigService;
import io.sxw.common.api.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统管理", description = "系统配置和操作日志管理接口")
@RestController
@RequestMapping("/admin/sys")
@RequiredArgsConstructor
public class SystemAdminController {
    private final SysConfigService cfg;
    private final AdminOpLogMapper logMapper;

    @Operation(summary = "设置系统配置", description = "设置或更新系统配置参数")
    @PostMapping("/config/set")
    public R<Void> set(@Valid @RequestBody SysConfigDTO dto) {
        cfg.put(dto.getKey(), dto.getValue());
        return R.ok(null);
    }

    @Operation(summary = "获取系统配置", description = "根据配置键获取对应的配置值")
    @GetMapping("/config/get")
    public R<String> get(@RequestParam String key) {
        return R.ok(cfg.get(key));
    }

    @Operation(summary = "获取所有系统配置", description = "获取系统中所有的配置项列表")
    @GetMapping("/config/all")
    public R<List<SysConfig>> all() {
        return R.ok(cfg.all());
    }

    @Operation(summary = "获取操作日志", description = "获取管理员操作日志列表")
    @GetMapping("/oplog/list")
    public R<List<AdminOpLog>> logs() {
        return R.ok(logMapper.selectList(new LambdaQueryWrapper<AdminOpLog>()
                .orderByDesc(AdminOpLog::getId)));
    }
}