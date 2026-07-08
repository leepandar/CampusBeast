package com.campusbeast.classs.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusbeast.classs.entity.School;
import com.campusbeast.classs.service.SchoolService;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/school")
public class SchoolController {

    private final SchoolService schoolService;

    public SchoolController(SchoolService schoolService) {
        this.schoolService = schoolService;
    }

    @GetMapping("/list")
    public R<Page<School>> list(Page<School> page, String schoolName) {
        LambdaQueryWrapper<School> wrapper = new LambdaQueryWrapper<>();
        if (schoolName != null && !schoolName.isEmpty()) {
            wrapper.like(School::getSchoolName, schoolName);
        }
        wrapper.eq(School::getDeleted, 0);
        Page<School> result = schoolService.page(page, wrapper);
        return R.success(result);
    }

    @GetMapping("/{id}")
    public R<School> getById(@PathVariable Long id) {
        School school = schoolService.getById(id);
        if (school == null) {
            throw new BusinessException(404, "学校不存在");
        }
        return R.success(school);
    }

    @PostMapping
    public R<School> create(@Validated @RequestBody CreateRequest request) {
        School school = new School();
        school.setSchoolName(request.getSchoolName());
        school.setAddress(request.getAddress());
        school.setLogo(request.getLogo());
        school.setStatus(1);
        schoolService.save(school);
        return R.success("创建成功", school);
    }

    @PutMapping("/{id}")
    public R<School> update(@PathVariable Long id, @RequestBody UpdateRequest request) {
        School school = schoolService.getById(id);
        if (school == null) {
            throw new BusinessException(404, "学校不存在");
        }
        if (request.getSchoolName() != null) {
            school.setSchoolName(request.getSchoolName());
        }
        if (request.getAddress() != null) {
            school.setAddress(request.getAddress());
        }
        if (request.getLogo() != null) {
            school.setLogo(request.getLogo());
        }
        schoolService.updateById(school);
        return R.success("更新成功", school);
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        schoolService.removeById(id);
        return R.success("删除成功");
    }

    @Data
    public static class CreateRequest {
        @NotBlank(message = "学校名称不能为空")
        private String schoolName;

        private String address;

        private String logo;
    }

    @Data
    public static class UpdateRequest {
        private String schoolName;
        private String address;
        private String logo;
    }

}