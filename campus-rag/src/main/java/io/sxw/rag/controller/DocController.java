package io.sxw.rag.controller;

import io.sxw.common.api.R;
import io.sxw.rag.dto.DocCreateDTO;
import io.sxw.rag.entity.RagDoc;
import io.sxw.rag.service.RagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "RAG文档", description = "RAG知识库文档管理接口")
@RestController
@RequestMapping("/rag/doc")
@RequiredArgsConstructor
public class DocController {
    private final RagService rag;

    @Operation(summary = "创建RAG文档", description = "创建新的RAG文档，支持URL抓取和文本内容")
    @PostMapping("/create")
    public R<Long> create(@Valid @RequestBody DocCreateDTO dto) {
        // demo：未实现 URL 抓取，若 dto.url 存在可在 RagService 中扩展抓取逻辑
        Long id = rag.createDoc(dto.getTitle(), dto.getText(), dto.getUrl(), dto.getTags());
        return R.ok(id);
    }

    @Operation(summary = "获取文档列表", description = "获取RAG知识库中的所有文档列表")
    @GetMapping("/list")
    public R<List<RagDoc>> list() {
        return R.ok(rag.listDoc());
    }

    @Operation(summary = "删除文档", description = "删除指定的RAG文档")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        rag.deleteDoc(id);
        return R.ok(null);
    }
}