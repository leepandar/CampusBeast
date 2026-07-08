package com.campusbeast.user.controller;

import com.campusbeast.common.response.R;
import com.campusbeast.user.entity.Achievement;
import com.campusbeast.user.entity.UserAchievement;
import com.campusbeast.user.service.AchievementService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/achievement")
public class AchievementController {

    private final AchievementService achievementService;

    public AchievementController(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    @GetMapping("/list")
    public R<List<Achievement>> listAll() {
        List<Achievement> achievements = achievementService.listAll();
        return R.success(achievements);
    }

    @GetMapping("/user/{userId}")
    public R<List<UserAchievement>> getUserAchievements(@PathVariable Long userId) {
        List<UserAchievement> userAchievements = achievementService.getUserAchievements(userId);
        return R.success(userAchievements);
    }

    @GetMapping("/user/{userId}/available")
    public R<List<Achievement>> getAvailableAchievements(@PathVariable Long userId) {
        List<Achievement> available = achievementService.getAvailableAchievements(userId);
        return R.success(available);
    }

    @PostMapping("/claim")
    public R<UserAchievement> claim(@RequestParam Long userId, @RequestParam Long achievementId) {
        UserAchievement userAchievement = achievementService.claimAchievement(userId, achievementId);
        return R.success("成就领取成功", userAchievement);
    }

}
