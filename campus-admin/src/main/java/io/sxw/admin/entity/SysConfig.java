package io.sxw.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("sc_sys_config")
public class SysConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String cfg_key;
    private String cfg_val;
}