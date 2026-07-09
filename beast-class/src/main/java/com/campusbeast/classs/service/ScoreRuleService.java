package com.campusbeast.classs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusbeast.classs.entity.ScoreRule;

import java.util.List;

public interface ScoreRuleService extends IService<ScoreRule> {

    List<ScoreRule> getRulesByClassId(Long classId);

    List<ScoreRule> getRulesByClassIdAndRole(Long classId, String role);

}
