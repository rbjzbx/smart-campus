package io.sxw.rag.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class QueryDTO {
    @NotBlank(message = "问题必填")
    private String question;
    private Integer topK = 5;
    private String filterTag; // 可选：仅在某标签内检索
}