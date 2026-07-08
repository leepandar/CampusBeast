package com.campusbeast.pet.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_beast")
public class Beast extends BaseEntity {

    private Long classId;

    private String name;

    private String species;

    private Integer stage;

    private Integer level;

    private Long exp;

    private Integer energy;

    private Integer health;

    private Integer happiness;

    private Integer affinity;

    private String avatar;

}