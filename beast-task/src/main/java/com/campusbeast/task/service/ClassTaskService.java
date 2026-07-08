package com.campusbeast.task.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusbeast.task.entity.ClassTask;

import java.util.List;

public interface ClassTaskService extends IService<ClassTask> {

    List<ClassTask> getActiveClassTasks(Long classId);

    ClassTask createClassTask(Long classId, Long taskId, String title, String description, Integer targetCount, Integer bonusExp, Integer bonusScore, String deadline);

    void onStudentCompleteTask(Long classId, Long studentId);

}
