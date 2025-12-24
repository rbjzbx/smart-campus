package io.sxw.services.controller;

import io.sxw.common.api.R;
import io.sxw.services.entity.Notice;
import io.sxw.services.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "公告通知", description = "系统公告通知查询接口")
@RestController
@RequestMapping("/svc/notice")
@RequiredArgsConstructor
public class NoticeController {
    private final NoticeService svc;

    @Operation(summary = "查询公告列表", description = "查询系统公告列表，支持按公告类型筛选")
    @GetMapping("/list")
    public R<List<Notice>> list(@RequestParam(required = false) String type) {
        return R.ok(svc.listByType(type));
    }
}