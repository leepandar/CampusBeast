package com.campusbeast.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusbeast.user.entity.Achievement;
import com.campusbeast.user.entity.UserAchievement;

import java.util.List;

public interface AchievementService extends IService<Achievement> {

    List<Achievement> listAll();

    List<UserAchievement> getUserAchievements(Long userId);

    UserAchievement claimAchievement(Long userId, Long achievementId);

    List<Achievement> getAvailableAchievements(Long userId);

}
