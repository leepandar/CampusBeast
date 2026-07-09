package com.campusbeast.classs.controller;

import com.campusbeast.classs.entity.ScoreLog;
import com.campusbeast.classs.entity.Student;
import com.campusbeast.classs.service.ScoreService;
import com.campusbeast.common.response.R;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/score")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @PostMapping("/add")
    public R<Student> addScore(@Validated @RequestBody AddScoreRequest request) {
        Student student = scoreService.addScore(request.getStudentId(), request.getScore(), request.getSource(), request.getRemark());
        return R.success("加分成功", student);
    }

    @PostMapping("/batch-add")
    public R<Void> batchAddScore(@Validated @RequestBody BatchAddScoreRequest request) {
        scoreService.batchAddScore(request.getStudentIds(), request.getScore(), request.getSource(), request.getRemark());
        return R.success("批量加分成功");
    }

    @PostMapping("/group-add")
    public R<Void> groupAddScore(@Validated @RequestBody GroupAddScoreRequest request) {
        // 先查小组成员，再批量加分（简化实现）
        scoreService.batchAddScore(request.getStudentIds(), request.getScore(), "GROUP", "小组加分");
        return R.success("小组加分成功");
    }

    @GetMapping("/log/class/{classId}")
    public R<List<ScoreLog>> classLogs(@PathVariable Long classId) {
        return R.success(scoreService.getScoreLogsByClassId(classId));
    }

    @GetMapping("/log/student/{studentId}")
    public R<List<ScoreLog>> studentLogs(@PathVariable Long studentId) {
        return R.success(scoreService.getScoreLogsByStudentId(studentId));
    }

    @Data
    public static class AddScoreRequest {
        @NotNull(message = "学生ID不能为空")
        private Long studentId;
        @NotNull(message = "积分不能为空")
        private Integer score;
        private String source;
        private String remark;
    }

    @Data
    public static class BatchAddScoreRequest {
        @NotNull(message = "学生ID列表不能为空")
        private List<Long> studentIds;
        @NotNull(message = "积分不能为空")
        private Integer score;
        private String source;
        private String remark;
    }

    @Data
    public static class GroupAddScoreRequest {
        @NotNull(message = "学生ID列表不能为空")
        private List<Long> studentIds;
        @NotNull(message = "积分不能为空")
        private Integer score;
    }

}
