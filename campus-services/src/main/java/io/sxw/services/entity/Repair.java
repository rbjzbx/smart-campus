package io.sxw.services.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("sc_repair")
public class Repair {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long user_id;
    private String type; // WATER_POWER / FURNITURE / NETWORK
    private String dorm;
    private String desc_text;
    private String image_url;
    private String status; // PENDING / PROCESSING / DONE
}