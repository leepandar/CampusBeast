package com.campusbeast.pet.controller;

import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import com.campusbeast.pet.entity.Beast;
import com.campusbeast.pet.service.BeastService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/beast")
public class BeastController {

    private final BeastService beastService;

    public BeastController(BeastService beastService) {
        this.beastService = beastService;
    }

    @GetMapping("/{id}")
    public R<Beast> getById(@PathVariable Long id) {
        Beast beast = beastService.getById(id);
        if (beast == null) {
            throw new BusinessException(404, "神兽不存在");
        }
        return R.success(beast);
    }

    @GetMapping("/class/{classId}")
    public R<Beast> getByClassId(@PathVariable Long classId) {
        Beast beast = beastService.getByClassId(classId);
        if (beast == null) {
            throw new BusinessException(404, "班级神兽不存在");
        }
        return R.success(beast);
    }

    @PostMapping
    public R<Beast> create(@Validated @RequestBody CreateRequest request) {
        Beast beast = new Beast();
        beast.setClassId(request.getClassId());
        beast.setName(request.getName());
        beast.setSpecies(request.getSpecies());
        beast.setStage(1);
        beast.setLevel(1);
        beast.setExp(0L);
        beast.setEnergy(100);
        beast.setHealth(100);
        beast.setHappiness(100);
        beast.setAffinity(0);
        beastService.save(beast);
        return R.success("创建成功", beast);
    }

    @PostMapping("/{id}/exp")
    public R<Beast> addExp(@PathVariable Long id, @RequestBody AddExpRequest request) {
        beastService.addExp(id, request.getExp(), request.getSource());
        Beast beast = beastService.getById(id);
        return R.success("经验增加成功", beast);
    }

    @Data
    public static class CreateRequest {
        @NotNull(message = "班级ID不能为空")
        private Long classId;

        @NotBlank(message = "神兽名称不能为空")
        private String name;

        private String species;
    }

    @Data
    public static class AddExpRequest {
        @NotNull(message = "经验值不能为空")
        private Integer exp;

        private String source;
    }

}