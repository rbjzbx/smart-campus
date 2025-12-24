package io.sxw.services.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("sc_notice")
public class Notice {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String type; // IMPORTANT / COLLEGE / EVENT
    private String title;
    private String content;
    private java.time.LocalDateTime created_at;
}