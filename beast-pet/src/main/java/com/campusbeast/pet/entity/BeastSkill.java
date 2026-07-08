package com.campusbeast.pet.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_beast_skill")
public class BeastSkill extends BaseEntity {

    private Long beastId;

    private String skillName;

    private String skillDesc;

    private Integer level;

    private String skillType;

    private Integer effectValue;

    private Integer requireLevel;

}
