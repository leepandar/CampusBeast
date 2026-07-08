package com.campusbeast.task.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.task.entity.StudentTask;
import com.campusbeast.task.entity.Task;
import com.campusbeast.task.mapper.StudentTaskMapper;
import com.campusbeast.task.mapper.TaskMapper;
import com.campusbeast.task.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    private final StudentTaskMapper studentTaskMapper;

    public TaskServiceImpl(StudentTaskMapper studentTaskMapper) {
        this.studentTaskMapper = studentTaskMapper;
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
    public void completeTask(Long studentTaskId) {
        StudentTask studentTask = studentTaskMapper.selectById(studentTaskId);
        if (studentTask == null || studentTask.getStatus() != 0) {
            return;
        }

        Task task = this.getById(studentTask.getTaskId());
        if (task == null) {
            return;
        }

        studentTask.setStatus(2);
        studentTask.setCompletedCount(studentTask.getCompletedCount() + 1);
        studentTask.setCompletedTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        studentTaskMapper.updateById(studentTask);

        log.info("任务完成: studentTaskId={}, taskId={}, studentId={}", studentTaskId, studentTask.getTaskId(), studentTask.getStudentId());
    }

}