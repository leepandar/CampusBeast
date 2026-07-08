package com.campusbeast.task.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.common.feign.PetFeignClient;
import com.campusbeast.common.feign.StudentFeignClient;
import com.campusbeast.task.entity.ScoreLog;
import com.campusbeast.task.entity.StudentTask;
import com.campusbeast.task.entity.Task;
import com.campusbeast.task.mapper.ScoreLogMapper;
import com.campusbeast.task.mapper.StudentTaskMapper;
import com.campusbeast.task.mapper.TaskMapper;
import com.campusbeast.task.service.ClassTaskService;
import com.campusbeast.task.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    private final StudentTaskMapper studentTaskMapper;
    private final ScoreLogMapper scoreLogMapper;
    private final PetFeignClient petFeignClient;
    private final StudentFeignClient studentFeignClient;
    private final ClassTaskService classTaskService;

    public TaskServiceImpl(StudentTaskMapper studentTaskMapper,
                           ScoreLogMapper scoreLogMapper,
                           PetFeignClient petFeignClient,
                           StudentFeignClient studentFeignClient,
                           ClassTaskService classTaskService) {
        this.studentTaskMapper = studentTaskMapper;
        this.scoreLogMapper = scoreLogMapper;
        this.petFeignClient = petFeignClient;
        this.studentFeignClient = studentFeignClient;
        this.classTaskService = classTaskService;
    }

    @Override
    public List<Task> getAvailableTasks(Long studentId) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Task::getStatus, 1);
        wrapper.eq(Task::getDeleted, 0);
        return this.list(wrapper);
    }

    @Override
    @Transactional
    public StudentTask acceptTask(Long studentId, Long taskId) {
        Task task = this.getById(taskId);
        if (task == null || task.getStatus() != 1) {
            return null;
        }

        LambdaQueryWrapper<StudentTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentTask::getStudentId, studentId);
        wrapper.eq(StudentTask::getTaskId, taskId);
        StudentTask existing = studentTaskMapper.selectOne(wrapper);

        if (existing != null) {
            if (existing.getStatus() == 0) {
                return existing;
            }
            if (task.getRepeatType() == 0 && existing.getStatus() == 2) {
                return null;
            }
            if (task.getRepeatType() != 0 && existing.getCompletedCount() >= task.getMaxCount()) {
                return null;
            }
        }

        StudentTask studentTask = new StudentTask();
        studentTask.setStudentId(studentId);
        studentTask.setTaskId(taskId);
        studentTask.setStatus(0);
        studentTask.setCompletedCount(0);
        studentTaskMapper.insert(studentTask);

        return studentTask;
    }

    @Override
    @Transactional
    public void completeTask(Long studentTaskId, Long classId) {
        StudentTask studentTask = studentTaskMapper.selectById(studentTaskId);
        if (studentTask == null || studentTask.getStatus() != 0) {
            return;
        }

        Task task = this.getById(studentTask.getTaskId());
        if (task == null) {
            return;
        }

        // 1. 更新任务状态
        studentTask.setStatus(2);
        studentTask.setCompletedCount(studentTask.getCompletedCount() + 1);
        studentTask.setCompletedTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        studentTaskMapper.updateById(studentTask);

        // 2. 给班级神兽加经验（通过 Feign 调用 beast-pet）
        if (task.getExpReward() != null && task.getExpReward() > 0 && classId != null) {
            try {
                Map<String, Object> expRequest = new HashMap<>();
                expRequest.put("exp", task.getExpReward());
                expRequest.put("source", "TASK:" + task.getTaskName());
                petFeignClient.addExp(classId, expRequest);
                log.info("神兽经验发放: classId={}, exp={}", classId, task.getExpReward());
            } catch (Exception e) {
                log.warn("神兽经验发放失败: classId={}, error={}", classId, e.getMessage());
            }
        }

        // 3. 给学生加积分（通过 Feign 调用 beast-class）
        Integer scoreReward = task.getExpReward() != null ? task.getExpReward() / 2 : 0;
        if (scoreReward > 0 && studentTask.getStudentId() != null) {
            try {
                studentFeignClient.addScore(studentTask.getStudentId(), scoreReward);

                // 记录积分流水
                ScoreLog scoreLog = new ScoreLog();
                scoreLog.setStudentId(studentTask.getStudentId());
                scoreLog.setScore(scoreReward);
                scoreLog.setSource("TASK:" + task.getTaskName());
                scoreLog.setRemark("完成任务: " + task.getTaskName());
                scoreLogMapper.insert(scoreLog);

                log.info("积分发放: studentId={}, score={}", studentTask.getStudentId(), scoreReward);
            } catch (Exception e) {
                log.warn("积分发放失败: studentId={}, error={}", studentTask.getStudentId(), e.getMessage());
            }
        }

        log.info("任务完成: studentTaskId={}, taskId={}, studentId={}", studentTaskId, studentTask.getTaskId(), studentTask.getStudentId());

        // 4. 通知班级任务进度更新
        if (classId != null) {
            try {
                classTaskService.onStudentCompleteTask(classId, studentTask.getStudentId());
            } catch (Exception e) {
                log.warn("班级任务进度更新失败: classId={}, error={}", classId, e.getMessage());
            }
        }
    }

}