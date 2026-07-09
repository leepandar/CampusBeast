package com.campusbeast.classs.controller;

import com.campusbeast.classs.entity.Student;
import com.campusbeast.classs.mapper.StudentMapper;
import com.campusbeast.common.response.R;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tool")
public class ClassToolController {

    private final StudentMapper studentMapper;

    // 内存存储点名记录（生产环境应使用 Redis）
    private final Map<Long, Set<Long>> rollCallHistory = new HashMap<>();

    public ClassToolController(StudentMapper studentMapper) {
        this.studentMapper = studentMapper;
    }

    @PostMapping("/roll-call")
    public R<Map<String, Object>> rollCall(@RequestParam Long classId, @RequestParam(defaultValue = "1") int count) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getClassId, classId);
        List<Student> students = studentMapper.selectList(wrapper);

        Set<Long> called = rollCallHistory.computeIfAbsent(classId, k -> new HashSet<>());

        // 过滤未点过的学生
        List<Student> available = students.stream()
                .filter(s -> !called.contains(s.getId()))
                .collect(Collectors.toList());

        // 如果全部点过，重置
        if (available.isEmpty()) {
            called.clear();
            available = new ArrayList<>(students);
        }

        // 随机抽取
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < Math.min(count, available.size()); i++) {
            int idx = ThreadLocalRandom.current().nextInt(available.size());
            Student student = available.remove(idx);
            called.add(student.getId());

            Map<String, Object> info = new HashMap<>();
            info.put("id", student.getId());
            info.put("name", student.getStudentName());
            info.put("studentNo", student.getStudentNo());
            result.add(info);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("selected", result);
        response.put("remaining", available.size());
        response.put("total", students.size());
        return R.success(response);
    }

    @PostMapping("/roll-call/reset")
    public R<Void> resetRollCall(@RequestParam Long classId) {
        rollCallHistory.remove(classId);
        return R.success("点名记录已重置");
    }

    @GetMapping("/roll-call/history")
    public R<Set<Long>> rollCallHistory(@RequestParam Long classId) {
        Set<Long> called = rollCallHistory.getOrDefault(classId, Collections.emptySet());
        return R.success(called);
    }

    @GetMapping("/students/{classId}")
    public R<List<Student>> classStudents(@PathVariable Long classId) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getClassId, classId)
                .orderByAsc(Student::getStudentNo);
        return R.success(studentMapper.selectList(wrapper));
    }

}
