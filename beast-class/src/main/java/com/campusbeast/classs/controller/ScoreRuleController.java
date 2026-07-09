package com.campusbeast.classs.controller;

import com.campusbeast.classs.entity.ScoreRule;
import com.campusbeast.classs.service.ScoreRuleService;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/score-rule")
public class ScoreRuleController {

    private final ScoreRuleService scoreRuleService;

    public ScoreRuleController(ScoreRuleService scoreRuleService) {
        this.scoreRuleService = scoreRuleService;
    }

    @GetMapping("/list")
    public R<List<ScoreRule>> list(@RequestParam Long classId, @RequestParam(required = false) String role) {
        if (role != null && !role.isEmpty()) {
            return R.success(scoreRuleService.getRulesByClassIdAndRole(classId, role));
        }
        return R.success(scoreRuleService.getRulesByClassId(classId));
    }

    @GetMapping("/{id}")
    public R<ScoreRule> getById(@PathVariable Long id) {
        ScoreRule rule = scoreRuleService.getById(id);
        if (rule == null) {
            throw new BusinessException(404, "规则不存在");
        }
        return R.success(rule);
    }

    @PostMapping
    public R<ScoreRule> create(@Validated @RequestBody CreateRuleRequest request) {
        ScoreRule rule = new ScoreRule();
        rule.setClassId(request.getClassId());
        rule.setName(request.getName());
        rule.setScore(request.getScore());
        rule.setCategory(request.getCategory() != null ? request.getCategory() : "CUSTOM");
        rule.setIcon(request.getIcon());
        rule.setApplicableRole(request.getApplicableRole() != null ? request.getApplicableRole() : "TEACHER");
        rule.setStatus(1);
        rule.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        scoreRuleService.save(rule);
        return R.success("规则创建成功", rule);
    }

    @PutMapping("/{id}")
    public R<ScoreRule> update(@PathVariable Long id, @RequestBody UpdateRuleRequest request) {
        ScoreRule rule = scoreRuleService.getById(id);
        if (rule == null) {
            throw new BusinessException(404, "规则不存在");
        }
        if (request.getName() != null) rule.setName(request.getName());
        if (request.getScore() != null) rule.setScore(request.getScore());
        if (request.getCategory() != null) rule.setCategory(request.getCategory());
        if (request.getIcon() != null) rule.setIcon(request.getIcon());
        if (request.getApplicableRole() != null) rule.setApplicableRole(request.getApplicableRole());
        if (request.getStatus() != null) rule.setStatus(request.getStatus());
        if (request.getSortOrder() != null) rule.setSortOrder(request.getSortOrder());
        scoreRuleService.updateById(rule);
        return R.success("规则更新成功", rule);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        scoreRuleService.removeById(id);
        return R.success("规则删除成功");
    }

    @Data
    public static class CreateRuleRequest {
        @NotNull(message = "班级ID不能为空")
        private Long classId;
        @NotBlank(message = "规则名称不能为空")
        private String name;
        @NotNull(message = "分值不能为空")
        private Integer score;
        private String category;
        private String icon;
        private String applicableRole;
        private Integer sortOrder;
    }

    @Data
    public static class UpdateRuleRequest {
        private String name;
        private Integer score;
        private String category;
        private String icon;
        private String applicableRole;
        private Integer status;
        private Integer sortOrder;
    }

}
