package com.gym.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("check_in")
public class CheckIn {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("member_id")
    private Long memberId;

    @TableField("member_name")
    private String memberName;

    @TableField("check_in_time")
    private LocalDateTime checkInTime;

    private Integer type;

    @TableField("course_id")
    private Long courseId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
