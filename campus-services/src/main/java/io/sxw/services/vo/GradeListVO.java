package io.sxw.services.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class GradeListVO {
    private String term;
    private Double gpa; // 简化：将分数映射到4分制（示例算法）
    private List<Item> items;


    @Data @NoArgsConstructor @AllArgsConstructor
    public static class Item {
        private String course;
        private Double credit;
        private Double score;
    }
}