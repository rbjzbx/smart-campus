package io.sxw.services.controller;

import io.sxw.common.api.R;
import io.sxw.services.dto.RepairCreateDTO;
import io.sxw.services.entity.Repair;
import io.sxw.services.service.RepairService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "报修服务", description = "宿舍报修服务接口")
@RestController
@RequestMapping("/svc/repair")
@RequiredArgsConstructor
public class RepairController {
    private final RepairService svc;

    @Operation(summary = "创建报修单", description = "创建新的宿舍报修单")
    @PostMapping("/create")
    public R<Long> create(@RequestHeader(value = "X-UID", required = false) Long uid,
                          @Valid @RequestBody RepairCreateDTO dto) {
        if (uid == null) uid = 1L;
        return R.ok(svc.create(uid, dto.getType(), dto.getDorm(), dto.getDescText(), dto.getImageUrl()));
    }

    @Operation(summary = "报修列表", description = "查询当前用户的报修单列表")
    @GetMapping("/list")
    public R<List<Repair>> list(@RequestHeader(value = "X-UID", required = false) Long uid) {
        if (uid == null) uid = 1L;
        return R.ok(svc.list(uid));
    }

    @Operation(summary = "查询进度", description = "查询指定报修单的当前进度")
    @GetMapping("/{id}/progress")
    public R<Repair> progress(@PathVariable Long id) {
        return R.ok(svc.get(id));
    }

    @Operation(summary = "更新状态", description = "更新报修单的处理状态（管理端使用）")
    @PostMapping("/{id}/status")
    public R<Void> set(@PathVariable Long id, @RequestParam String status) {
        svc.progress(id, status);
        return R.ok(null);
    }
}