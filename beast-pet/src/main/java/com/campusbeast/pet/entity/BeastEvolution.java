package com.campusbeast.pet.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_beast_evolution")
public class BeastEvolution extends BaseEntity {

    private String species;

    private Integer fromStage;

    private Integer toStage;

    private Integer requireLevel;

    private Long requireExp;

    private String conditionType;

    private String conditionValue;

    private String targetName;

    private String targetAvatar;

}