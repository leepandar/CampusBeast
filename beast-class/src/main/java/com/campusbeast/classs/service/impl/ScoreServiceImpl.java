package com.campusbeast.classs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusbeast.classs.entity.ScoreLog;
import com.campusbeast.classs.entity.Student;
import com.campusbeast.classs.mapper.ScoreLogMapper;
import com.campusbeast.classs.mapper.StudentMapper;
import com.campusbeast.classs.service.ScoreService;
import com.campusbeast.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ScoreServiceImpl implements ScoreService {

    private final StudentMapper studentMapper;
    private final ScoreLogMapper scoreLogMapper;

    public ScoreServiceImpl(StudentMapper studentMapper, ScoreLogMapper scoreLogMapper) {
        this.studentMapper = studentMapper;
        this.scoreLogMapper = scoreLogMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Student addScore(Long studentId, Integer score, String source, String remark) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }

        int beforeScore = student.getScore();
        student.setScore(beforeScore + score);
        student.setGrowthValue(student.getGrowthValue() + Math.max(score, 0));
        studentMapper.updateById(student);

        // 记录流水
        ScoreLog scoreLog = new ScoreLog();
        scoreLog.setStudentId(studentId);
        scoreLog.setScore(score);
        scoreLog.setSource(source);
        scoreLog.setRemark(remark);
        scoreLogMapper.insert(scoreLog);

        log.info("学生[{}]积分变化：{} → {}，来源：{}", studentId, beforeScore, student.getScore(), source);
        return student;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAddScore(List<Long> studentIds, Integer score, String source, String remark) {
        for (Long studentId : studentIds) {
            addScore(studentId, score, source, remark);
        }
    }

    @Override
    public List<ScoreLog> getScoreLogsByClassId(Long classId) {
        // 先查班级所有学生
        LambdaQueryWrapper<Student> studentWrapper = new LambdaQueryWrapper<>();
        studentWrapper.eq(Student::getClassId, classId);
        List<Student> students = studentMapper.selectList(studentWrapper);
        List<Long> studentIds = students.stream().map(Student::getId).collect(Collectors.toList());

        if (studentIds.isEmpty()) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<ScoreLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ScoreLog::getStudentId, studentIds)
                .orderByDesc(ScoreLog::getCreateTime);
        return scoreLogMapper.selectList(wrapper);
    }

    @Override
    public List<ScoreLog> getScoreLogsByStudentId(Long studentId) {
        LambdaQueryWrapper<ScoreLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreLog::getStudentId, studentId)
                .orderByDesc(ScoreLog::getCreateTime);
        return scoreLogMapper.selectList(wrapper);
    }

    @Override
    public List<Map<String, Object>> getStudentScoreTrend(Long studentId, String period) {
        LambdaQueryWrapper<ScoreLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreLog::getStudentId, studentId);

        LocalDateTime since = switch (period) {
            case "week" -> LocalDateTime.now().minusWeeks(1);
            case "month" -> LocalDateTime.now().minusMonths(1);
            default -> LocalDateTime.now().minusDays(7);
        };
        wrapper.ge(ScoreLog::getCreateTime, since);
        wrapper.orderByAsc(ScoreLog::getCreateTime);

        List<ScoreLog> logs = scoreLogMapper.selectList(wrapper);

        // 按天聚合
        Map<String, Integer> dailyMap = new LinkedHashMap<>();
        int cumulative = 0;
        for (ScoreLog log : logs) {
            String day = log.getCreateTime().toLocalDate().toString();
            cumulative += log.getScore();
            dailyMap.put(day, cumulative);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        dailyMap.forEach((day, value) -> {
            Map<String, Object> point = new HashMap<>();
            point.put("date", day);
            point.put("score", value);
            result.add(point);
        });
        return result;
    }

    @Override
    public Map<String, Object> getClassOverview(Long classId) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getClassId, classId);
        List<Student> students = studentMapper.selectList(wrapper);

        Map<String, Object> overview = new HashMap<>();
        overview.put("totalStudents", students.size());

        if (students.isEmpty()) {
            overview.put("avgScore", 0);
            overview.put("totalScore", 0);
            overview.put("topStudents", Collections.emptyList());
            return overview;
        }

        int totalScore = students.stream().mapToInt(Student::getScore).sum();
        overview.put("totalScore", totalScore);
        overview.put("avgScore", totalScore / students.size());

        // 排行榜 Top 10
        List<Map<String, Object>> topStudents = students.stream()
                .sorted((a, b) -> b.getScore() - a.getScore())
                .limit(10)
                .map(s -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", s.getId());
                    m.put("name", s.getStudentName());
                    m.put("score", s.getScore());
                    m.put("avatar", null);
                    return m;
                })
                .collect(Collectors.toList());
        overview.put("topStudents", topStudents);

        return overview;
    }

}
