package com.campusbeast.pet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.pet.entity.BeastSkill;
import com.campusbeast.pet.mapper.BeastSkillMapper;
import com.campusbeast.pet.service.BeastSkillService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class BeastSkillServiceImpl extends ServiceImpl<BeastSkillMapper, BeastSkill> implements BeastSkillService {

    @Override
    public List<BeastSkill> getSkillsByBeastId(Long beastId) {
        LambdaQueryWrapper<BeastSkill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BeastSkill::getBeastId, beastId);
        wrapper.eq(BeastSkill::getDeleted, 0);
        wrapper.orderByAsc(BeastSkill::getRequireLevel);
        return this.list(wrapper);
    }

    @Override
    @Transactional
    public BeastSkill learnSkill(Long beastId, String skillName, String skillDesc, String skillType, Integer effectValue, Integer requireLevel) {
        // 检查是否已学会
        LambdaQueryWrapper<BeastSkill> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(BeastSkill::getBeastId, beastId);
        checkWrapper.eq(BeastSkill::getSkillName, skillName);
        checkWrapper.eq(BeastSkill::getDeleted, 0);
        if (this.count(checkWrapper) > 0) {
            return null;
        }

        BeastSkill skill = new BeastSkill();
        skill.setBeastId(beastId);
        skill.setSkillName(skillName);
        skill.setSkillDesc(skillDesc);
        skill.setSkillType(skillType);
        skill.setEffectValue(effectValue);
        skill.setRequireLevel(requireLevel);
        skill.setLevel(1);
        this.save(skill);

        log.info("神兽学习技能: beastId={}, skill={}", beastId, skillName);
        return skill;
    }

    @Override
    @Transactional
    public void upgradeSkill(Long skillId) {
        BeastSkill skill = this.getById(skillId);
        if (skill == null) {
            return;
        }
        skill.setLevel(skill.getLevel() + 1);
        skill.setEffectValue(skill.getEffectValue() + 5);
        this.updateById(skill);
        log.info("技能升级: skillId={}, level={}", skillId, skill.getLevel());
    }

    @Override
    @Transactional
    public void autoUnlockSkills(Long beastId, int beastLevel) {
        // 根据神兽等级自动解锁预设技能
        if (beastLevel >= 5) {
            tryLearnSkill(beastId, "火焰冲击", "释放火焰冲击，提升全队经验获取10%", "BUFF", 10, 5);
        }
        if (beastLevel >= 10) {
            tryLearnSkill(beastId, "守护之盾", "提升全队积分获取15%", "BUFF", 15, 10);
        }
        if (beastLevel >= 15) {
            tryLearnSkill(beastId, "智慧之光", "提升任务奖励20%", "BUFF", 20, 15);
        }
        if (beastLevel >= 20) {
            tryLearnSkill(beastId, "团结之力", "全班完成任务时额外获得经验", "PASSIVE", 25, 20);
        }
        if (beastLevel >= 30) {
            tryLearnSkill(beastId, "神兽咆哮", "大幅提升全班积分获取30%", "ACTIVE", 30, 30);
        }
    }

    private void tryLearnSkill(Long beastId, String name, String desc, String type, int effect, int requireLevel) {
        LambdaQueryWrapper<BeastSkill> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BeastSkill::getBeastId, beastId);
        wrapper.eq(BeastSkill::getSkillName, name);
        wrapper.eq(BeastSkill::getDeleted, 0);
        if (this.count(wrapper) == 0) {
            learnSkill(beastId, name, desc, type, effect, requireLevel);
        }
    }

}
