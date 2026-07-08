package com.campusbeast.task.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_class_task")
public class ClassTask extends BaseEntity {

    private Long classId;

    private Long taskId;

    private String title;

    private String description;

    private Integer targetCount;

    private Integer completedCount;

    private Integer status;

    private Integer bonusExp;

    private Integer bonusScore;

    private String deadline;

}
