package com.campusbeast.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusbeast.shop.entity.LotteryConfig;
import com.campusbeast.shop.entity.LotteryRecord;

import java.util.List;

public interface LotteryService extends IService<LotteryConfig> {

    List<LotteryConfig> getConfigsByClassId(Long classId);

    LotteryRecord draw(Long studentId, Long configId);

    List<LotteryRecord> getRecordsByStudentId(Long studentId);

}
