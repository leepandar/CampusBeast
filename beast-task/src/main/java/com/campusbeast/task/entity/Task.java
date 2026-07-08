package com.campusbeast.task.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_task")
public class Task extends BaseEntity {

    private String taskName;

    private String taskType;

    private Integer difficulty;

    private Integer expReward;

    private Integer energyReward;

    private Integer healthReward;

    private Integer happinessReward;

    private Integer affinityReward;

    private String description;

    private String icon;

    private Integer status;

    private Integer repeatType;

    private Integer maxCount;

}