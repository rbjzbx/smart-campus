package io.sxw.rag.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data @NoArgsConstructor @AllArgsConstructor
public class SourceVO {
    private Long docId;
    private String title;
    private Integer ord;
    private String snippet;
}