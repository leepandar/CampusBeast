package com.campusbeast.shop.controller;

import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import com.campusbeast.shop.entity.LotteryConfig;
import com.campusbeast.shop.entity.LotteryRecord;
import com.campusbeast.shop.service.LotteryService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lottery")
public class LotteryController {

    private final LotteryService lotteryService;

    public LotteryController(LotteryService lotteryService) {
        this.lotteryService = lotteryService;
    }

    @GetMapping("/config/list")
    public R<List<LotteryConfig>> list(@RequestParam Long classId) {
        return R.success(lotteryService.getConfigsByClassId(classId));
    }

    @GetMapping("/config/{id}")
    public R<LotteryConfig> getById(@PathVariable Long id) {
        LotteryConfig config = lotteryService.getById(id);
        if (config == null) {
            throw new BusinessException(404, "抽奖活动不存在");
        }
        return R.success(config);
    }

    @PostMapping("/config")
    public R<LotteryConfig> create(@Validated @RequestBody CreateConfigRequest request) {
        LotteryConfig config = new LotteryConfig();
        config.setClassId(request.getClassId());
        config.setName(request.getName());
        config.setLotteryType(request.getLotteryType());
        config.setCostScore(request.getCostScore() != null ? request.getCostScore() : 0);
        config.setCostCoin(request.getCostCoin() != null ? request.getCostCoin() : 0);
        config.setPrizes(request.getPrizes());
        config.setStatus(1);
        config.setStartTime(request.getStartTime());
        config.setEndTime(request.getEndTime());
        lotteryService.save(config);
        return R.success("抽奖活动创建成功", config);
    }

    @PutMapping("/config/{id}")
    public R<LotteryConfig> update(@PathVariable Long id, @RequestBody UpdateConfigRequest request) {
        LotteryConfig config = lotteryService.getById(id);
        if (config == null) {
            throw new BusinessException(404, "抽奖活动不存在");
        }
        if (request.getName() != null) config.setName(request.getName());
        if (request.getPrizes() != null) config.setPrizes(request.getPrizes());
        if (request.getCostScore() != null) config.setCostScore(request.getCostScore());
        if (request.getCostCoin() != null) config.setCostCoin(request.getCostCoin());
        if (request.getStatus() != null) config.setStatus(request.getStatus());
        lotteryService.updateById(config);
        return R.success("抽奖活动更新成功", config);
    }

    @PostMapping("/draw")
    public R<LotteryRecord> draw(@Validated @RequestBody DrawRequest request) {
        LotteryRecord record = lotteryService.draw(request.getStudentId(), request.getConfigId());
        return R.success(record);
    }

    @GetMapping("/record/student/{studentId}")
    public R<List<LotteryRecord>> records(@PathVariable Long studentId) {
        return R.success(lotteryService.getRecordsByStudentId(studentId));
    }

    @Data
    public static class CreateConfigRequest {
        @NotNull(message = "班级ID不能为空")
        private Long classId;
        @NotBlank(message = "活动名称不能为空")
        private String name;
        @NotBlank(message = "抽奖类型不能为空")
        private String lotteryType;
        private Integer costScore;
        private Integer costCoin;
        @NotBlank(message = "奖品列表不能为空")
        private String prizes;
        private String startTime;
        private String endTime;
    }

    @Data
    public static class UpdateConfigRequest {
        private String name;
        private String prizes;
        private Integer costScore;
        private Integer costCoin;
        private Integer status;
    }

    @Data
    public static class DrawRequest {
        @NotNull(message = "学生ID不能为空")
        private Long studentId;
        @NotNull(message = "抽奖配置ID不能为空")
        private Long configId;
    }

}
