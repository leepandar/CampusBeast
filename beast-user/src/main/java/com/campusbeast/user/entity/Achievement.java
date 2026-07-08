package com.campusbeast.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_achievement")
public class Achievement extends BaseEntity {

    private String name;

    private String description;

    private String conditionType;

    private Integer conditionValue;

    private Integer rewardExp;

    private String icon;

}
