package com.campusbeast.shop.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_lottery_config")
public class LotteryConfig extends BaseEntity {

    private Long classId;

    private String name;

    private String lotteryType;

    private Integer costScore;

    private Integer costCoin;

    private String prizes;

    private Integer status;

    private String startTime;

    private String endTime;

}
