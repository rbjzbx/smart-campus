package io.sxw.services.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("sc_grade")
public class Grade {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long user_id;
    private String term; // 学期，如 2025-1
    private String course;
    private Double credit; // 学分
    private Double score; // 分数 0-100
}