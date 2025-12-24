package io.sxw.admin.dto;

import lombok.Data;


@Data
public class UserQueryDTO {
    private String role; // STUDENT/TEACHER/ADMIN
    private String college; // 学院
    private String keyword; // 学号/姓名/手机号
}
