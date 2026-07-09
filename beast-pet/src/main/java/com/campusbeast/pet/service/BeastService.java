package com.campusbeast.pet.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusbeast.pet.entity.Beast;
import com.campusbeast.pet.entity.BeastEvolution;
import com.campusbeast.pet.entity.BeastGrowthLog;

import java.util.List;

public interface BeastService extends IService<Beast> {

    Beast getByClassId(Long classId);

    void addExp(Long beastId, Integer exp, String source);

    void evolve(Long beastId);

    List<BeastGrowthLog> getGrowthLogs(Long beastId);

    List<BeastEvolution> getEvolutionPath(String species);

    List<BeastEvolution> listEvolutions();

}