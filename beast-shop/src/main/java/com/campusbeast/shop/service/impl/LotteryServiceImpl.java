package com.campusbeast.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.shop.entity.LotteryConfig;
import com.campusbeast.shop.entity.LotteryRecord;
import com.campusbeast.shop.mapper.LotteryConfigMapper;
import com.campusbeast.shop.mapper.LotteryRecordMapper;
import com.campusbeast.shop.service.LotteryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
public class LotteryServiceImpl extends ServiceImpl<LotteryConfigMapper, LotteryConfig> implements LotteryService {

    private final LotteryRecordMapper lotteryRecordMapper;

    public LotteryServiceImpl(LotteryRecordMapper lotteryRecordMapper) {
        this.lotteryRecordMapper = lotteryRecordMapper;
    }

    @Override
    public List<LotteryConfig> getConfigsByClassId(Long classId) {
        LambdaQueryWrapper<LotteryConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryConfig::getClassId, classId)
                .eq(LotteryConfig::getStatus, 1);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LotteryRecord draw(Long studentId, Long configId) {
        LotteryConfig config = getById(configId);
        if (config == null) {
            throw new BusinessException(404, "抽奖活动不存在");
        }
        if (config.getStatus() != 1) {
            throw new BusinessException(400, "抽奖活动已关闭");
        }

        // 解析奖品列表，按概率抽奖
        JSONArray prizes = JSON.parseArray(config.getPrizes());
        if (prizes == null || prizes.isEmpty()) {
            throw new BusinessException(400, "奖品配置为空");
        }

        double random = ThreadLocalRandom.current().nextDouble();
        double cumulative = 0.0;
        JSONObject wonPrize = null;

        for (int i = 0; i < prizes.size(); i++) {
            JSONObject prize = prizes.getJSONObject(i);
            double probability = prize.getDoubleValue("probability");
            cumulative += probability;
            if (random <= cumulative) {
                wonPrize = prize;
                break;
            }
        }

        // 创建抽奖记录
        LotteryRecord record = new LotteryRecord();
        record.setStudentId(studentId);
        record.setConfigId(configId);

        if (wonPrize != null) {
            record.setPrizeName(wonPrize.getString("name"));
            record.setPrizeIcon(wonPrize.getString("icon"));
            record.setIsWon(1);
        } else {
            record.setPrizeName("谢谢参与");
            record.setIsWon(0);
        }

        lotteryRecordMapper.insert(record);
        log.info("学生[{}]参与抽奖[{}]，结果：{}", studentId, config.getName(), record.getPrizeName());
        return record;
    }

    @Override
    public List<LotteryRecord> getRecordsByStudentId(Long studentId) {
        LambdaQueryWrapper<LotteryRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryRecord::getStudentId, studentId)
                .orderByDesc(LotteryRecord::getCreateTime);
        return lotteryRecordMapper.selectList(wrapper);
    }

}
