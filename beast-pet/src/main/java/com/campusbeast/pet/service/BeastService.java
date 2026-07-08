package com.campusbeast.pet.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusbeast.pet.entity.Beast;

public interface BeastService extends IService<Beast> {

    Beast getByClassId(Long classId);

    void addExp(Long beastId, Integer exp, String source);

    void evolve(Long beastId);

}