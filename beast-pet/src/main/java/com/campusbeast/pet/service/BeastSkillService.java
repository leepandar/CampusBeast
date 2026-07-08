package com.campusbeast.pet.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusbeast.pet.entity.BeastSkill;

import java.util.List;

public interface BeastSkillService extends IService<BeastSkill> {

    List<BeastSkill> getSkillsByBeastId(Long beastId);

    BeastSkill learnSkill(Long beastId, String skillName, String skillDesc, String skillType, Integer effectValue, Integer requireLevel);

    void upgradeSkill(Long skillId);

    void autoUnlockSkills(Long beastId, int beastLevel);

}
