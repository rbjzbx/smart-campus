package io.sxw.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("sc_admin_oplog")
public class AdminOpLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String operator;
    private String action;
    private String ip;
    private java.time.LocalDateTime created_at = java.time.LocalDateTime.now();
}