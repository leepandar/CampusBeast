package com.campusbeast.user.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusbeast.api.feign.PetFeignClient;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import com.campusbeast.user.entity.ParentBinding;
import com.campusbeast.user.entity.StudentProfile;
import com.campusbeast.user.mapper.ParentBindingMapper;
import com.campusbeast.user.mapper.StudentProfileMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/parent")
public class ParentController {

    private final ParentBindingMapper parentBindingMapper;
    private final StudentProfileMapper studentProfileMapper;
    private final PetFeignClient petFeignClient;

    public ParentController(ParentBindingMapper parentBindingMapper,
                            StudentProfileMapper studentProfileMapper,
                            PetFeignClient petFeignClient) {
        this.parentBindingMapper = parentBindingMapper;
        this.studentProfileMapper = studentProfileMapper;
        this.petFeignClient = petFeignClient;
    }

    @PostMapping("/bind")
    public R<ParentBinding> bind(@RequestParam String bindCode) {
        String loginId = (String) StpUtil.getLoginId();

        // 检查绑定码
        LambdaQueryWrapper<ParentBinding> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ParentBinding::getBindCode, bindCode)
                .eq(ParentBinding::getStatus, 1);
        ParentBinding existing = parentBindingMapper.selectOne(wrapper);
        if (existing != null) {
            throw new BusinessException(400, "该绑定码已被使用");
        }

        // 查找绑定码对应的学生记录
        LambdaQueryWrapper<StudentProfile> studentWrapper = new LambdaQueryWrapper<>();
        studentWrapper.eq(StudentProfile::getBindCode, bindCode);
        StudentProfile student = studentProfileMapper.selectOne(studentWrapper);
        if (student == null) {
            throw new BusinessException(404, "绑定码无效");
        }

        ParentBinding binding = new ParentBinding();
        binding.setParentUserId(Long.parseLong(loginId));
        binding.setStudentId(student.getId());
        binding.setBindCode(bindCode);
        binding.setStatus(1);
        parentBindingMapper.insert(binding);

        return R.success("绑定成功", binding);
    }

    @GetMapping("/children")
    public R<List<Map<String, Object>>> children() {
        String loginId = (String) StpUtil.getLoginId();

        LambdaQueryWrapper<ParentBinding> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ParentBinding::getParentUserId, Long.parseLong(loginId))
                .eq(ParentBinding::getStatus, 1);
        List<ParentBinding> bindings = parentBindingMapper.selectList(wrapper);

        List<Map<String, Object>> result = bindings.stream().map(b -> {
            StudentProfile student = studentProfileMapper.selectById(b.getStudentId());
            Map<String, Object> map = new HashMap<>();
            map.put("studentId", student.getId());
            map.put("name", student.getStudentName());
            map.put("score", student.getScore());
            map.put("coin", student.getCoin());
            map.put("growthValue", student.getGrowthValue());
            map.put("classId", student.getClassId());
            return map;
        }).collect(Collectors.toList());

        return R.success(result);
    }

    @GetMapping("/child/{studentId}/beast")
    public R<Object> childBeast(@PathVariable Long studentId) {
        // 验证家长是否有权查看
        verifyParentPermission(studentId);
        // 通过 Feign 获取神兽信息（按班级）
        StudentProfile student = studentProfileMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }
        R<Object> beastResult = petFeignClient.getBeastByClassId(student.getClassId());
        return beastResult;
    }

    @GetMapping("/child/{studentId}/growth")
    public R<Map<String, Object>> childGrowth(@PathVariable Long studentId) {
        verifyParentPermission(studentId);
        StudentProfile student = studentProfileMapper.selectById(studentId);
        if (student == null) {
            throw new BusinessException(404, "学生不存在");
        }
        Map<String, Object> growth = new HashMap<>();
        growth.put("score", student.getScore());
        growth.put("coin", student.getCoin());
        growth.put("growthValue", student.getGrowthValue());
        return R.success(growth);
    }

    private void verifyParentPermission(Long studentId) {
        String loginId = (String) StpUtil.getLoginId();
        LambdaQueryWrapper<ParentBinding> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ParentBinding::getParentUserId, Long.parseLong(loginId))
                .eq(ParentBinding::getStudentId, studentId)
                .eq(ParentBinding::getStatus, 1);
        ParentBinding binding = parentBindingMapper.selectOne(wrapper);
        if (binding == null) {
            throw new BusinessException(403, "无权查看该学生信息");
        }
    }

}
