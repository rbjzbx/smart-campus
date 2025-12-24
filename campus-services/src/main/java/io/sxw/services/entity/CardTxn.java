package io.sxw.services.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("sc_card_txn")
public class CardTxn {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long user_id;
    private Double amount;
    private String type; // CANTEEN / SUPERMARKET
    private java.time.LocalDateTime created_at; // 可映射自动
}