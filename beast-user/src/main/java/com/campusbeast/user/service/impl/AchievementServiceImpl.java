package com.campusbeast.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.user.entity.Achievement;
import com.campusbeast.user.entity.UserAchievement;
import com.campusbeast.user.mapper.AchievementMapper;
import com.campusbeast.user.mapper.UserAchievementMapper;
import com.campusbeast.user.service.AchievementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AchievementServiceImpl extends ServiceImpl<AchievementMapper, Achievement> implements AchievementService {

    private final UserAchievementMapper userAchievementMapper;

    public AchievementServiceImpl(UserAchievementMapper userAchievementMapper) {
        this.userAchievementMapper = userAchievementMapper;
    }

    @Override
    public List<Achievement> listAll() {
        LambdaQueryWrapper<Achievement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Achievement::getDeleted, 0);
        return this.list(wrapper);
    }

    @Override
    public List<UserAchievement> getUserAchievements(Long userId) {
        LambdaQueryWrapper<UserAchievement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAchievement::getUserId, userId);
        wrapper.eq(UserAchievement::getDeleted, 0);
        wrapper.orderByDesc(UserAchievement::getReceiveTime);
        return userAchievementMapper.selectList(wrapper);
    }

    @Override
    public UserAchievement claimAchievement(Long userId, Long achievementId) {
        Achievement achievement = this.getById(achievementId);
        if (achievement == null) {
            throw new BusinessException(404, "成就不存在");
        }

        // 检查是否已领取
        LambdaQueryWrapper<UserAchievement> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(UserAchievement::getUserId, userId);
        checkWrapper.eq(UserAchievement::getAchievementId, achievementId);
        UserAchievement existing = userAchievementMapper.selectOne(checkWrapper);
        if (existing != null) {
            throw new BusinessException(400, "成就已领取");
        }

        UserAchievement userAchievement = new UserAchievement();
        userAchievement.setUserId(userId);
        userAchievement.setAchievementId(achievementId);
        userAchievement.setReceiveTime(LocalDateTime.now());
        userAchievementMapper.insert(userAchievement);

        log.info("成就领取: userId={}, achievementId={}", userId, achievementId);
        return userAchievement;
    }

    @Override
    public List<Achievement> getAvailableAchievements(Long userId) {
        List<UserAchievement> userAchievements = getUserAchievements(userId);
        List<Long> claimedIds = userAchievements.stream()
                .map(UserAchievement::getAchievementId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<Achievement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Achievement::getDeleted, 0);
        if (!claimedIds.isEmpty()) {
            wrapper.notIn(Achievement::getId, claimedIds);
        }
        return this.list(wrapper);
    }

}
