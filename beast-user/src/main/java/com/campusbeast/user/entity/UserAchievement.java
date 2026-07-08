package com.campusbeast.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_user_achievement")
public class UserAchievement extends BaseEntity {

    private Long userId;

    private Long achievementId;

    private LocalDateTime receiveTime;

}
