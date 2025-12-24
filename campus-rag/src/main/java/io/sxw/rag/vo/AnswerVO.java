package io.sxw.rag.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.List;


@Data @NoArgsConstructor @AllArgsConstructor
public class AnswerVO {
    private String answer;
    private List<SourceVO> sources;
}