package com.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("member_course")
public class MemberCourse {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("member_id")
    private Long memberId;

    @TableField("member_name")
    private String memberName;

    @TableField("course_id")
    private Long courseId;

    @TableField("course_name")
    private String courseName;

    private LocalDate date;

    private String time;

    private Integer status;

    @TableField("check_in")
    private Integer checkIn;

    @TableField(exist = false)
    private Long coachId;

    @TableField(exist = false)
    private String coachName;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
