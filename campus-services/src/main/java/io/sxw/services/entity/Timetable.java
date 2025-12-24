package io.sxw.services.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("sc_timetable")
public class Timetable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long user_id;
    private Integer week;
    private Integer weekday; // 1-7
    private String section; // 如 "1-2节"
    private String course;
    private String teacher;
    private String room;
}