package com.campusbeast.classs.controller;

import com.alibaba.excel.EasyExcel;
import com.campusbeast.classs.entity.ScoreLog;
import com.campusbeast.classs.entity.Student;
import com.campusbeast.classs.mapper.StudentMapper;
import com.campusbeast.classs.service.ScoreService;
import com.campusbeast.common.response.R;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/report")
public class GrowthReportController {

    private final ScoreService scoreService;
    private final StudentMapper studentMapper;

    public GrowthReportController(ScoreService scoreService, StudentMapper studentMapper) {
        this.scoreService = scoreService;
        this.studentMapper = studentMapper;
    }

    @GetMapping("/student/{studentId}/trend")
    public R<List<Map<String, Object>>> studentTrend(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "week") String period) {
        return R.success(scoreService.getStudentScoreTrend(studentId, period));
    }

    @GetMapping("/class/{classId}/overview")
    public R<Map<String, Object>> classOverview(@PathVariable Long classId) {
        return R.success(scoreService.getClassOverview(classId));
    }

    @GetMapping("/class/{classId}/export")
    public void exportExcel(@PathVariable Long classId, HttpServletResponse response) throws IOException {
        // 查班级学生
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getClassId, classId);
        List<Student> students = studentMapper.selectList(wrapper);

        // 构建导出数据
        List<Map<String, Object>> exportData = students.stream()
                .sorted((a, b) -> b.getScore() - a.getScore())
                .map(s -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("姓名", s.getStudentName());
                    row.put("学号", s.getStudentNo());
                    row.put("积分", s.getScore());
                    row.put("班币", s.getCoin());
                    row.put("成长值", s.getGrowthValue());
                    return row;
                })
                .collect(Collectors.toList());

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("班级积分报表", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

        if (!exportData.isEmpty()) {
            List<List<String>> head = exportData.get(0).keySet().stream()
                    .map(key -> Collections.singletonList(key.toString()))
                    .collect(Collectors.toList());
            List<List<Object>> data = exportData.stream()
                    .map(row -> new ArrayList<>(row.values()))
                    .collect(Collectors.toList());
            EasyExcel.write(response.getOutputStream())
                    .head(head)
                    .sheet("积分报表")
                    .doWrite(data);
        }
    }

}
