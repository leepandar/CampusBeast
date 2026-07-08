package com.campusbeast.pet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.pet.entity.Beast;
import com.campusbeast.pet.entity.BeastGrowthLog;
import com.campusbeast.pet.mapper.BeastGrowthLogMapper;
import com.campusbeast.pet.mapper.BeastMapper;
import com.campusbeast.pet.service.BeastService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class BeastServiceImpl extends ServiceImpl<BeastMapper, Beast> implements BeastService {

    private final BeastGrowthLogMapper growthLogMapper;

    public BeastServiceImpl(BeastGrowthLogMapper growthLogMapper) {
        this.growthLogMapper = growthLogMapper;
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

        int beforeExp = beast.getExp().intValue();
        beast.setExp(beast.getExp() + exp);

        int levelUpCount = checkLevelUp(beast);

        this.updateById(beast);

        BeastGrowthLog log = new BeastGrowthLog();
        log.setBeastId(beastId);
        log.setChangeType("EXP");
        log.setChangeValue(exp);
        log.setBeforeValue(beforeExp);
        log.setAfterValue(beast.getExp().intValue());
        log.setSource(source);
        growthLogMapper.insert(log);

        if (levelUpCount > 0) {
            BeastGrowthLog levelLog = new BeastGrowthLog();
            levelLog.setBeastId(beastId);
            levelLog.setChangeType("LEVEL_UP");
            levelLog.setChangeValue(levelUpCount);
            levelLog.setSource(source);
            growthLogMapper.insert(levelLog);

            evolve(beastId);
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

        if (currentLevel >= 10 && currentStage < 6) {
            beast.setStage(currentStage + 1);
            this.updateById(beast);

            BeastGrowthLog log = new BeastGrowthLog();
            log.setBeastId(beastId);
            log.setChangeType("EVOLVE");
            log.setChangeValue(1);
            log.setSource("LEVEL_UP");
            growthLogMapper.insert(log);

            log.info("神兽进化: beastId={}, stage={}", beastId, beast.getStage());
        }
    }

}