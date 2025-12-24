package io.sxw.rag.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class DocCreateDTO {
    @NotBlank(message = "标题必填")
    private String title;
    private String text; // 直接粘贴的正文
    private String url; // 可选：从URL拉取（示例未实现抓取，仅占位）
    private String tags; // 逗号分隔标签，如：政策,奖学金
}