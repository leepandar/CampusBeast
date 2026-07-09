package com.campusbeast.pet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.pet.entity.Beast;
import com.campusbeast.pet.entity.BeastEvolution;
import com.campusbeast.pet.entity.BeastGrowthLog;
import com.campusbeast.pet.mapper.BeastEvolutionMapper;
import com.campusbeast.pet.mapper.BeastGrowthLogMapper;
import com.campusbeast.pet.mapper.BeastMapper;
import com.campusbeast.pet.service.BeastService;
import com.campusbeast.pet.service.BeastSkillService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class BeastServiceImpl extends ServiceImpl<BeastMapper, Beast> implements BeastService {

    private final BeastGrowthLogMapper growthLogMapper;
    private final BeastEvolutionMapper evolutionMapper;
    private final BeastSkillService beastSkillService;

    public BeastServiceImpl(BeastGrowthLogMapper growthLogMapper, BeastEvolutionMapper evolutionMapper, BeastSkillService beastSkillService) {
        this.growthLogMapper = growthLogMapper;
        this.evolutionMapper = evolutionMapper;
        this.beastSkillService = beastSkillService;
    }

    @Override
    public Beast getByClassId(Long classId) {
        LambdaQueryWrapper<Beast> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Beast::getClassId, classId);
        wrapper.eq(Beast::getDeleted, 0);
        return this.getOne(wrapper);
    }

    @Override
    @Transactional
    public void addExp(Long beastId, Integer exp, String source) {
        Beast beast = this.getById(beastId);
        if (beast == null) {
            return;
        }

        long beforeExp = beast.getExp();
        beast.setExp(beast.getExp() + exp);

        int levelUpCount = checkLevelUp(beast);

        this.updateById(beast);

        BeastGrowthLog expLog = new BeastGrowthLog();
        expLog.setBeastId(beastId);
        expLog.setChangeType("EXP");
        expLog.setChangeValue(exp);
        expLog.setBeforeValue((int) beforeExp);
        expLog.setAfterValue((int) beast.getExp().longValue());
        expLog.setSource(source);
        growthLogMapper.insert(expLog);

        if (levelUpCount > 0) {
            BeastGrowthLog levelLog = new BeastGrowthLog();
            levelLog.setBeastId(beastId);
            levelLog.setChangeType("LEVEL_UP");
            levelLog.setChangeValue(levelUpCount);
            levelLog.setBeforeValue(beast.getLevel() - levelUpCount);
            levelLog.setAfterValue(beast.getLevel());
            levelLog.setSource(source);
            growthLogMapper.insert(levelLog);

            // 尝试进化（使用配置表）
            evolve(beastId);

            // 根据新等级自动解锁技能
            beastSkillService.autoUnlockSkills(beastId, beast.getLevel());
        }
    }

    private int checkLevelUp(Beast beast) {
        int level = beast.getLevel();
        long exp = beast.getExp();
        int levelUpCount = 0;

        while (exp >= calculateExpForLevel(level + 1)) {
            exp -= calculateExpForLevel(level + 1);
            level++;
            levelUpCount++;
        }

        beast.setLevel(level);
        beast.setExp(exp);

        return levelUpCount;
    }

    private long calculateExpForLevel(int level) {
        return (long) (100 * Math.pow(1.5, level - 1));
    }

    @Override
    @Transactional
    public void evolve(Long beastId) {
        Beast beast = this.getById(beastId);
        if (beast == null) {
            return;
        }

        int currentStage = beast.getStage();
        int currentLevel = beast.getLevel();
        String species = beast.getSpecies();

        // 从配置表查找可用的进化路径
        LambdaQueryWrapper<BeastEvolution> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BeastEvolution::getSpecies, species);
        wrapper.eq(BeastEvolution::getFromStage, currentStage);
        wrapper.le(BeastEvolution::getRequireLevel, currentLevel);
        wrapper.le(BeastEvolution::getRequireExp, beast.getExp());
        wrapper.eq(BeastEvolution::getDeleted, 0);
        wrapper.orderByDesc(BeastEvolution::getToStage);
        wrapper.last("LIMIT 1");

        BeastEvolution evolution = evolutionMapper.selectOne(wrapper);

        if (evolution != null) {
            int beforeStage = beast.getStage();
            beast.setStage(evolution.getToStage());

            // 如果配置了进化后名称，更新神兽名称
            if (evolution.getTargetName() != null && !evolution.getTargetName().isEmpty()) {
                beast.setName(evolution.getTargetName());
            }
            // 如果配置了进化后头像，更新头像
            if (evolution.getTargetAvatar() != null && !evolution.getTargetAvatar().isEmpty()) {
                beast.setAvatar(evolution.getTargetAvatar());
            }

            this.updateById(beast);

            BeastGrowthLog evolveLog = new BeastGrowthLog();
            evolveLog.setBeastId(beastId);
            evolveLog.setChangeType("EVOLVE");
            evolveLog.setChangeValue(evolution.getToStage() - beforeStage);
            evolveLog.setBeforeValue(beforeStage);
            evolveLog.setAfterValue(beast.getStage());
            evolveLog.setSource("STAGE_EVOLUTION");
            evolveLog.setRemark("从阶段" + beforeStage + "进化为阶段" + beast.getStage());
            growthLogMapper.insert(evolveLog);

            log.info("神兽进化: beastId={}, species={}, stage={}->{}", beastId, species, beforeStage, beast.getStage());
        }
    }

    @Override
    public List<BeastGrowthLog> getGrowthLogs(Long beastId) {
        LambdaQueryWrapper<BeastGrowthLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BeastGrowthLog::getBeastId, beastId);
        wrapper.eq(BeastGrowthLog::getDeleted, 0);
        wrapper.orderByDesc(BeastGrowthLog::getCreateTime);
        return growthLogMapper.selectList(wrapper);
    }

    @Override
    public List<BeastEvolution> getEvolutionPath(String species) {
        LambdaQueryWrapper<BeastEvolution> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BeastEvolution::getSpecies, species);
        wrapper.eq(BeastEvolution::getDeleted, 0);
        wrapper.orderByAsc(BeastEvolution::getFromStage);
        return evolutionMapper.selectList(wrapper);
    }

    @Override
    public List<BeastEvolution> listEvolutions() {
        LambdaQueryWrapper<BeastEvolution> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BeastEvolution::getDeleted, 0);
        wrapper.orderByAsc(BeastEvolution::getSpecies)
                .orderByAsc(BeastEvolution::getFromStage);
        return evolutionMapper.selectList(wrapper);
    }

}