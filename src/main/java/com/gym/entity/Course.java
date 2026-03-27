package com.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("course")
public class Course {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    @TableField("coach_id")
    private Long coachId;

    @TableField("coach_name")
    private String coachName;

    private LocalDate date;

    private String time;

    private String place;

    private Integer capacity;

    private Integer enrolled;

    private Integer status;

    private String intro;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
