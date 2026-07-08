package com.campusbeast.classs.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusbeast.classs.entity.Student;
import com.campusbeast.classs.entity.StudentGrowthLog;
import com.campusbeast.classs.mapper.StudentGrowthLogMapper;
import com.campusbeast.classs.mapper.StudentMapper;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/student")
public class StudentController {

    private final StudentMapper studentMapper;
    private final StudentGrowthLogMapper growthLogMapper;

    public StudentController(StudentMapper studentMapper, StudentGrowthLogMapper growthLogMapper) {
        this.studentMapper = studentMapper;
        this.growthLogMapper = growthLogMapper;
    }

    @GetMapping("/{id}")
    public R<Student> getById(@PathVariable Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }
        return R.success(student);
    }

    @GetMapping("/class/{classId}")
    public R<List<Student>> getByClassId(@PathVariable Long classId) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getClassId, classId);
        wrapper.eq(Student::getDeleted, 0);
        List<Student> students = studentMapper.selectList(wrapper);
        return R.success(students);
    }

    @PostMapping("/{id}/addScore")
    public R<Void> addScore(@PathVariable Long id, @RequestParam Integer score) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }
        int beforeScore = student.getScore();
        student.setScore(student.getScore() + score);
        studentMapper.updateById(student);

        // 记录积分变更日志
        recordGrowthLog(id, "SCORE", score, beforeScore, student.getScore(), "ADD_SCORE", "积分变更");
        return R.success();
    }

    @PostMapping("/{id}/addGrowth")
    public R<Void> addGrowthValue(@PathVariable Long id, @RequestParam Integer growthValue, @RequestParam(required = false) String source) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }
        int beforeGrowth = student.getGrowthValue() != null ? student.getGrowthValue() : 0;
        student.setGrowthValue(beforeGrowth + growthValue);
        studentMapper.updateById(student);

        recordGrowthLog(id, "GROWTH", growthValue, beforeGrowth, student.getGrowthValue(), source != null ? source : "SYSTEM", "成长值变更");
        return R.success();
    }

    @GetMapping("/{id}/growth-logs")
    public R<List<StudentGrowthLog>> getGrowthLogs(@PathVariable Long id) {
        LambdaQueryWrapper<StudentGrowthLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentGrowthLog::getStudentId, id);
        wrapper.eq(StudentGrowthLog::getDeleted, 0);
        wrapper.orderByDesc(StudentGrowthLog::getCreateTime);
        List<StudentGrowthLog> logs = growthLogMapper.selectList(wrapper);
        return R.success(logs);
    }

    @GetMapping("/class/{classId}/ranking")
    public R<List<Student>> getStudentRankingByClass(@PathVariable Long classId) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getClassId, classId);
        wrapper.eq(Student::getDeleted, 0);
        wrapper.orderByDesc(Student::getScore);
        List<Student> students = studentMapper.selectList(wrapper);
        return R.success(students);
    }

    private void recordGrowthLog(Long studentId, String changeType, int changeValue, int beforeValue, int afterValue, String source, String remark) {
        StudentGrowthLog log = new StudentGrowthLog();
        log.setStudentId(studentId);
        log.setChangeType(changeType);
        log.setChangeValue(changeValue);
        log.setBeforeValue(beforeValue);
        log.setAfterValue(afterValue);
        log.setSource(source);
        log.setRemark(remark);
        growthLogMapper.insert(log);
    }

}
