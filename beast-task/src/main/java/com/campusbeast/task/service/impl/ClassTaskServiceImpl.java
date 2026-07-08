package com.campusbeast.task.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.common.feign.PetFeignClient;
import com.campusbeast.common.feign.StudentFeignClient;
import com.campusbeast.task.entity.ClassTask;
import com.campusbeast.task.mapper.ClassTaskMapper;
import com.campusbeast.task.service.ClassTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ClassTaskServiceImpl extends ServiceImpl<ClassTaskMapper, ClassTask> implements ClassTaskService {

    private final PetFeignClient petFeignClient;
    private final StudentFeignClient studentFeignClient;

    public ClassTaskServiceImpl(PetFeignClient petFeignClient, StudentFeignClient studentFeignClient) {
        this.petFeignClient = petFeignClient;
        this.studentFeignClient = studentFeignClient;
    }

    @Override
    public List<ClassTask> getActiveClassTasks(Long classId) {
        LambdaQueryWrapper<ClassTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClassTask::getClassId, classId);
        wrapper.eq(ClassTask::getStatus, 1);
        wrapper.eq(ClassTask::getDeleted, 0);
        return this.list(wrapper);
    }

    @Override
    @Transactional
    public ClassTask createClassTask(Long classId, Long taskId, String title, String description,
                                      Integer targetCount, Integer bonusExp, Integer bonusScore, String deadline) {
        ClassTask classTask = new ClassTask();
        classTask.setClassId(classId);
        classTask.setTaskId(taskId);
        classTask.setTitle(title);
        classTask.setDescription(description);
        classTask.setTargetCount(targetCount);
        classTask.setCompletedCount(0);
        classTask.setStatus(1);
        classTask.setBonusExp(bonusExp);
        classTask.setBonusScore(bonusScore);
        classTask.setDeadline(deadline);
        this.save(classTask);

        log.info("班级任务创建: classId={}, title={}, target={}", classId, title, targetCount);
        return classTask;
    }

    @Override
    @Transactional
    public void onStudentCompleteTask(Long classId, Long studentId) {
        List<ClassTask> activeTasks = getActiveClassTasks(classId);
        if (activeTasks.isEmpty()) {
            return;
        }

        for (ClassTask classTask : activeTasks) {
            classTask.setCompletedCount(classTask.getCompletedCount() + 1);

            // 检查是否全班完成
            if (classTask.getCompletedCount() >= classTask.getTargetCount()) {
                classTask.setStatus(2); // 已完成

                // 发放班级奖励
                triggerBonusRewards(classTask);
                log.info("班级任务完成! classTaskId={}, classId={}, bonusExp={}, bonusScore={}",
                        classTask.getId(), classId, classTask.getBonusExp(), classTask.getBonusScore());
            }

            this.updateById(classTask);
        }
    }

    private void triggerBonusRewards(ClassTask classTask) {
        // 给班级神兽发放额外经验
        if (classTask.getBonusExp() != null && classTask.getBonusExp() > 0) {
            try {
                Map<String, Object> expRequest = new HashMap<>();
                expRequest.put("exp", classTask.getBonusExp());
                expRequest.put("source", "CLASS_TASK_BONUS:" + classTask.getTitle());
                petFeignClient.addExp(classTask.getClassId(), expRequest);
                log.info("班级任务奖励发放-神兽经验: classId={}, exp={}", classTask.getClassId(), classTask.getBonusExp());
            } catch (Exception e) {
                log.warn("班级任务奖励发放失败(经验): {}", e.getMessage());
            }
        }

        // 给全班学生发放额外积分（通过通知机制，这里记录日志）
        if (classTask.getBonusScore() != null && classTask.getBonusScore() > 0) {
            log.info("班级任务奖励-全班积分bonus: classId={}, score={}", classTask.getClassId(), classTask.getBonusScore());
        }
    }

}
