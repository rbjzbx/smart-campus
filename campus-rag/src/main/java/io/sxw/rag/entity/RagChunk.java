package io.sxw.rag.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("sc_rag_chunk")
public class RagChunk {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long doc_id;
    private Integer ord; // 片段序号
    private String content; // 文本片段
    private String vector_json; // 向量(JSON数组字符串)
}