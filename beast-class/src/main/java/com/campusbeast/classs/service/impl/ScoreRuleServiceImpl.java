package com.campusbeast.classs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.classs.entity.ScoreRule;
import com.campusbeast.classs.mapper.ScoreRuleMapper;
import com.campusbeast.classs.service.ScoreRuleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScoreRuleServiceImpl extends ServiceImpl<ScoreRuleMapper, ScoreRule> implements ScoreRuleService {

    @Override
    public List<ScoreRule> getRulesByClassId(Long classId) {
        LambdaQueryWrapper<ScoreRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreRule::getClassId, classId)
                .eq(ScoreRule::getStatus, 1)
                .orderByAsc(ScoreRule::getSortOrder);
        return list(wrapper);
    }

    @Override
    public List<ScoreRule> getRulesByClassIdAndRole(Long classId, String role) {
        LambdaQueryWrapper<ScoreRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreRule::getClassId, classId)
                .eq(ScoreRule::getStatus, 1)
                .and(w -> w.eq(ScoreRule::getApplicableRole, role)
                        .or().eq(ScoreRule::getApplicableRole, "ALL"))
                .orderByAsc(ScoreRule::getSortOrder);
        return list(wrapper);
    }

}
