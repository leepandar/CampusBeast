package com.campusbeast.pet.controller;

import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import com.campusbeast.pet.entity.Beast;
import com.campusbeast.pet.entity.BeastEvolution;
import com.campusbeast.pet.entity.BeastGrowthLog;
import com.campusbeast.pet.entity.BeastSkill;
import com.campusbeast.pet.service.BeastService;
import com.campusbeast.pet.service.BeastSkillService;
import com.campusbeast.pet.service.RankService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/beast")
public class BeastController {

    private final BeastService beastService;
    private final BeastSkillService beastSkillService;
    private final RankService rankService;

    public BeastController(BeastService beastService, BeastSkillService beastSkillService, RankService rankService) {
        this.beastService = beastService;
        this.beastSkillService = beastSkillService;
        this.rankService = rankService;
    }

    @GetMapping("/{id}")
    public R<Beast> getById(@PathVariable Long id) {
        Beast beast = beastService.getById(id);
        if (beast == null) {
            throw new BusinessException(404, "神兽不存在");
        }
        return R.success(beast);
    }

    @GetMapping("/list")
    public R<List<Beast>> list() {
        List<Beast> beasts = beastService.list();
        return R.success(beasts);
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
        if (beast != null) {
            rankService.updateClassRank(beast.getClassId(), beast.getId(), beast.getName(), beast.getLevel(), beast.getExp());
        }
        return R.success("经验增加成功", beast);
    }

    @PostMapping("/class/{classId}/exp")
    public R<Beast> addExpByClassId(@PathVariable Long classId, @RequestBody Map<String, Object> request) {
        Beast beast = beastService.getByClassId(classId);
        if (beast == null) {
            throw new BusinessException(404, "班级神兽不存在");
        }
        Integer exp = (Integer) request.get("exp");
        String source = (String) request.get("source");
        if (exp != null && exp > 0) {
            beastService.addExp(beast.getId(), exp, source);
        }
        Beast updated = beastService.getById(beast.getId());
        if (updated != null) {
            rankService.updateClassRank(updated.getClassId(), updated.getId(), updated.getName(), updated.getLevel(), updated.getExp());
        }
        return R.success("经验增加成功", updated);
    }

    @GetMapping("/rank/list")
    public R<List<Map<String, Object>>> rankList(@RequestParam(defaultValue = "50") int top) {
        List<Map<String, Object>> rankList = rankService.getClassRankList(top);
        return R.success(rankList);
    }

    @GetMapping("/rank/class/{classId}")
    public R<Map<String, Object>> classRank(@PathVariable Long classId) {
        Map<String, Object> rank = rankService.getClassRank(classId);
        return R.success(rank);
    }

    @PostMapping("/rank/school/{schoolId}")
    public R<Void> updateSchoolRank(@PathVariable Long schoolId, @RequestParam String schoolName, @RequestParam long totalScore) {
        rankService.updateSchoolRank(schoolId, schoolName, totalScore);
        return R.success("学校排行榜更新成功");
    }

    @GetMapping("/rank/school/list")
    public R<List<Map<String, Object>>> schoolRankList(@RequestParam(defaultValue = "50") int top) {
        List<Map<String, Object>> rankList = rankService.getSchoolRankList(top);
        return R.success(rankList);
    }

    @GetMapping("/rank/school/{schoolId}")
    public R<Map<String, Object>> schoolRank(@PathVariable Long schoolId) {
        Map<String, Object> rank = rankService.getSchoolRank(schoolId);
        return R.success(rank);
    }

    @GetMapping("/{id}/growth-logs")
    public R<List<BeastGrowthLog>> getGrowthLogs(@PathVariable Long id) {
        List<BeastGrowthLog> logs = beastService.getGrowthLogs(id);
        return R.success(logs);
    }

    @GetMapping("/evolution/{species}")
    public R<List<BeastEvolution>> getEvolutionPath(@PathVariable String species) {
        List<BeastEvolution> evolutions = beastService.getEvolutionPath(species);
        return R.success(evolutions);
    }

    @GetMapping("/{id}/skills")
    public R<List<BeastSkill>> getSkills(@PathVariable Long id) {
        List<BeastSkill> skills = beastSkillService.getSkillsByBeastId(id);
        return R.success(skills);
    }

    @PostMapping("/skill/learn")
    public R<BeastSkill> learnSkill(@Validated @RequestBody LearnSkillRequest request) {
        BeastSkill skill = beastSkillService.learnSkill(request.getBeastId(), request.getSkillName(),
                request.getSkillDesc(), request.getSkillType(), request.getEffectValue(), request.getRequireLevel());
        if (skill == null) {
            throw new BusinessException(400, "技能已学会");
        }
        return R.success("技能学习成功", skill);
    }

    @PostMapping("/skill/{id}/upgrade")
    public R<Void> upgradeSkill(@PathVariable Long id) {
        beastSkillService.upgradeSkill(id);
        return R.success("技能升级成功");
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

    @Data
    public static class LearnSkillRequest {
        @NotNull(message = "神兽ID不能为空")
        private Long beastId;

        @NotBlank(message = "技能名称不能为空")
        private String skillName;

        private String skillDesc;

        private String skillType;

        private Integer effectValue;

        private Integer requireLevel;
    }

}