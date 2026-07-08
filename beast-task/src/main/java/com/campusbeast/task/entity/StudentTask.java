package com.campusbeast.task.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_student_task")
public class StudentTask extends BaseEntity {

    private Long studentId;

    private Long taskId;

    private Integer status;

    private Integer completedCount;

    private String completedTime;

}