package io.sxw.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("sc_user_social")
public class SocialAccount {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long user_id; // 关联 sc_user.id
    private String provider; // DINGTALK/FEISHU
    private String open_id; // 平台 openId/unionId
}