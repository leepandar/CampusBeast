package com.campusbeast.task.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusbeast.task.entity.Task;
import com.campusbeast.task.entity.StudentTask;

import java.util.List;

public interface TaskService extends IService<Task> {

    List<Task> getAvailableTasks(Long studentId);

    StudentTask acceptTask(Long studentId, Long taskId);

    void completeTask(Long studentTaskId, Long classId);

}