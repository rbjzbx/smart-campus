package io.sxw.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("sc_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String user_no; // 学号/工号
    private String nickname;
    private String avatar;
    private String college;
    private String dept;
    private String phone;
    private String password; // BCrypt
    private String role; // STUDENT/TEACHER/ADMIN
    private Integer status; // 1 正常 0 禁用
}