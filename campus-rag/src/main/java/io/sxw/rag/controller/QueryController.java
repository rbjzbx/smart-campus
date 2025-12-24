package io.sxw.rag.controller;

import io.sxw.common.api.R;
import io.sxw.rag.dto.QueryDTO;
import io.sxw.rag.service.RagService;
import io.sxw.rag.vo.AnswerVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "RAG查询", description = "RAG知识库查询接口")
@RestController
@RequestMapping("/rag")
@RequiredArgsConstructor
public class QueryController {
    private final RagService rag;

    @Operation(summary = "知识库查询", description = "在RAG知识库中检索相关问题并返回答案")
    @PostMapping("/query")
    public R<AnswerVO> query(@Valid @RequestBody QueryDTO dto) {
        return R.ok(rag.query(dto.getQuestion(), dto.getTopK() == null ? 5 : dto.getTopK(), dto.getFilterTag()));
    }
}