package com.campusbeast.classs.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusbeast.classs.entity.Classs;
import com.campusbeast.classs.service.ClassService;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/class")
public class ClassController {

    private final ClassService classService;

    public ClassController(ClassService classService) {
        this.classService = classService;
    }

    @GetMapping("/list")
    public R<Page<Classs>> list(Page<Classs> page, Long schoolId, Long gradeId) {
        LambdaQueryWrapper<Classs> wrapper = new LambdaQueryWrapper<>();
        if (schoolId != null) {
            wrapper.eq(Classs::getSchoolId, schoolId);
        }
        if (gradeId != null) {
            wrapper.eq(Classs::getGradeId, gradeId);
        }
        wrapper.eq(Classs::getDeleted, 0);
        Page<Classs> result = classService.page(page, wrapper);
        return R.success(result);
    }

    @GetMapping("/{id}")
    public R<Classs> getById(@PathVariable Long id) {
        Classs classs = classService.getById(id);
        if (classs == null) {
            throw new BusinessException(404, "班级不存在");
        }
        return R.success(classs);
    }

    @PostMapping
    public R<Classs> create(@Validated @RequestBody CreateRequest request) {
        Classs classs = new Classs();
        classs.setSchoolId(request.getSchoolId());
        classs.setGradeId(request.getGradeId());
        classs.setClassName(request.getClassName());
        classs.setTeacherId(request.getTeacherId());
        classService.save(classs);
        return R.success("创建成功", classs);
    }

    @Data
    public static class CreateRequest {
        @NotNull(message = "学校ID不能为空")
        private Long schoolId;

        @NotNull(message = "年级ID不能为空")
        private Long gradeId;

        @NotBlank(message = "班级名称不能为空")
        private String className;

        private Long teacherId;
    }

}