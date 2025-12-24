package io.sxw.admin.controller;

import io.sxw.admin.dto.NoticeDTO;
import io.sxw.admin.service.AdminNoticeService;
import io.sxw.common.api.R;
import io.sxw.services.entity.Notice;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "公告管理", description = "系统公告管理接口")
@RestController
@RequestMapping("/admin/notice")
@RequiredArgsConstructor
public class NoticeAdminController {
    private final AdminNoticeService svc;

    @Operation(summary = "获取公告列表", description = "查询系统公告列表，支持按公告类型筛选")
    @GetMapping("/list")
    public R<List<Notice>> list(@RequestParam(required = false) String type) {
        return R.ok(svc.list(type));
    }

    @Operation(summary = "保存公告", description = "创建或修改系统公告")
    @PostMapping("/save")
    public R<Long> save(@Valid @RequestBody NoticeDTO dto) {
        return R.ok(svc.save(dto.getId(), dto.getType(), dto.getTitle(), dto.getContent()));
    }

    @Operation(summary = "删除公告", description = "删除指定的系统公告")
    @DeleteMapping("/{id}")
    public R<Void> del(@PathVariable Long id) {
        svc.delete(id);
        return R.ok(null);
    }
}