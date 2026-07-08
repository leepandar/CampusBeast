package com.campusbeast.task.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import com.campusbeast.task.entity.ClassTask;
import com.campusbeast.task.entity.StudentTask;
import com.campusbeast.task.entity.Task;
import com.campusbeast.task.service.ClassTaskService;
import com.campusbeast.task.service.TaskService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/task")
public class TaskController {

    private final TaskService taskService;
    private final ClassTaskService classTaskService;

    public TaskController(TaskService taskService, ClassTaskService classTaskService) {
        this.taskService = taskService;
        this.classTaskService = classTaskService;
    }

    @GetMapping("/list")
    public R<List<Task>> list(Long studentId) {
        List<Task> tasks = taskService.getAvailableTasks(studentId);
        return R.success(tasks);
    }

    @GetMapping("/{id}")
    public R<Task> getById(@PathVariable Long id) {
        Task task = taskService.getById(id);
        if (task == null) {
            throw new BusinessException(404, "任务不存在");
        }
        return R.success(task);
    }

    @PostMapping
    public R<Task> create(@Validated @RequestBody CreateRequest request) {
        Task task = new Task();
        task.setTaskName(request.getTaskName());
        task.setTaskType(request.getTaskType());
        task.setDifficulty(request.getDifficulty());
        task.setExpReward(request.getExpReward());
        task.setEnergyReward(request.getEnergyReward());
        task.setHealthReward(request.getHealthReward());
        task.setHappinessReward(request.getHappinessReward());
        task.setAffinityReward(request.getAffinityReward());
        task.setDescription(request.getDescription());
        task.setIcon(request.getIcon());
        task.setStatus(1);
        task.setRepeatType(request.getRepeatType());
        task.setMaxCount(request.getMaxCount());
        taskService.save(task);
        return R.success("创建成功", task);
    }

    @PostMapping("/accept")
    public R<StudentTask> acceptTask(@Validated @RequestBody AcceptRequest request) {
        StudentTask studentTask = taskService.acceptTask(request.getStudentId(), request.getTaskId());
        if (studentTask == null) {
            throw new BusinessException(400, "无法接受任务");
        }
        return R.success("任务已接受", studentTask);
    }

    @PostMapping("/complete/{studentTaskId}")
    public R<Void> completeTask(@PathVariable Long studentTaskId, @RequestParam Long classId) {
        taskService.completeTask(studentTaskId, classId);
        return R.success("任务完成");
    }

    @GetMapping("/class/{classId}/tasks")
    public R<List<ClassTask>> getClassTasks(@PathVariable Long classId) {
        List<ClassTask> classTasks = classTaskService.getActiveClassTasks(classId);
        return R.success(classTasks);
    }

    @PostMapping("/class-task")
    public R<ClassTask> createClassTask(@Validated @RequestBody CreateClassTaskRequest request) {
        ClassTask classTask = classTaskService.createClassTask(
                request.getClassId(), request.getTaskId(), request.getTitle(),
                request.getDescription(), request.getTargetCount(),
                request.getBonusExp(), request.getBonusScore(), request.getDeadline());
        return R.success("班级任务创建成功", classTask);
    }

    @Data
    public static class CreateRequest {
        @NotBlank(message = "任务名称不能为空")
        private String taskName;

        private String taskType;

        private Integer difficulty;

        private Integer expReward;

        private Integer energyReward;

        private Integer healthReward;

        private Integer happinessReward;

        private Integer affinityReward;

        private String description;

        private String icon;

        private Integer repeatType;

        private Integer maxCount;
    }

    @Data
    public static class AcceptRequest {
        @NotNull(message = "学生ID不能为空")
        private Long studentId;

        @NotNull(message = "任务ID不能为空")
        private Long taskId;
    }

    @Data
    public static class CreateClassTaskRequest {
        @NotNull(message = "班级ID不能为空")
        private Long classId;

        private Long taskId;

        @NotBlank(message = "任务标题不能为空")
        private String title;

        private String description;

        @NotNull(message = "目标人数不能为空")
        private Integer targetCount;

        private Integer bonusExp;

        private Integer bonusScore;

        private String deadline;
    }

}