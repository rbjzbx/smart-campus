package io.sxw.rag.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("sc_rag_doc")
public class RagDoc {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String tags; // 逗号分隔
    private String source_url; // 可选
}