package io.sxw.services.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("sc_card")
public class Card {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long user_id;
    private Double balance; // 余额
    private Integer lost; // 0/1
}