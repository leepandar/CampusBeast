package com.campusbeast.shop.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_lottery_record")
public class LotteryRecord extends BaseEntity {

    private Long studentId;

    private Long configId;

    private String prizeName;

    private String prizeIcon;

    private Integer isWon;

}
