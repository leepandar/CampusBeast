package com.campusbeast.pet.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_beast_growth_log")
public class BeastGrowthLog extends BaseEntity {

    private Long beastId;

    private String changeType;

    private Integer changeValue;

    private Integer beforeValue;

    private Integer afterValue;

    private String source;

    private String remark;

}