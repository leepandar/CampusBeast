package com.campusbeast.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusbeast.common.response.R;
import com.campusbeast.user.entity.StudentProfile;
import com.campusbeast.user.mapper.StudentProfileMapper;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/student")
public class StudentController {

    private final StudentProfileMapper studentProfileMapper;

    public StudentController(StudentProfileMapper studentProfileMapper) {
        this.studentProfileMapper = studentProfileMapper;
    }

    @GetMapping("/list/class/{classId}")
    public R<List<StudentProfile>> listByClass(@PathVariable Long classId) {
        LambdaQueryWrapper<StudentProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentProfile::getClassId, classId)
                .orderByAsc(StudentProfile::getStudentNo);
        return R.success(studentProfileMapper.selectList(wrapper));
    }

    @GetMapping("/qrcode/{studentId}")
    public R<Map<String, String>> generateBindCode(@PathVariable Long studentId) {
        StudentProfile student = studentProfileMapper.selectById(studentId);
        if (student == null) {
            return R.error("学生不存在");
        }

        // 生成或复用绑定码
        String bindCode = student.getBindCode();
        if (bindCode == null || bindCode.isEmpty()) {
            bindCode = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            student.setBindCode(bindCode);
            studentProfileMapper.updateById(student);
        }

        Map<String, String> result = new HashMap<>();
        result.put("bindCode", bindCode);
        result.put("studentName", student.getStudentName());
        return R.success(result);
    }

    @PostMapping("/reset-bindcode/{studentId}")
    public R<Map<String, String>> resetBindCode(@PathVariable Long studentId) {
        StudentProfile student = studentProfileMapper.selectById(studentId);
        if (student == null) {
            return R.error("学生不存在");
        }

        String newCode = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        student.setBindCode(newCode);
        studentProfileMapper.updateById(student);

        Map<String, String> result = new HashMap<>();
        result.put("bindCode", newCode);
        return R.success("绑定码已重置", result);
    }

}
