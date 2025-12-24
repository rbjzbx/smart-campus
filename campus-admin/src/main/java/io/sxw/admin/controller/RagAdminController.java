package io.sxw.admin.controller;

import io.sxw.admin.service.AdminRagService;
import io.sxw.common.api.R;
import io.sxw.rag.entity.RagDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "RAG文档管理", description = "RAG知识库文档管理接口")
@RestController
@RequestMapping("/admin/rag")
@RequiredArgsConstructor
public class RagAdminController {
    private final AdminRagService svc;

    @Operation(summary = "获取RAG文档列表", description = "获取RAG知识库中的所有文档列表")
    @GetMapping("/docs")
    public R<List<RagDoc>> docs() {
        return R.ok(svc.docs());
    }

    @Operation(summary = "删除RAG文档", description = "删除RAG知识库中的指定文档")
    @DeleteMapping("/doc/{id}")
    public R<Void> del(@PathVariable Long id) {
        svc.deleteDoc(id);
        return R.ok(null);
    }
}