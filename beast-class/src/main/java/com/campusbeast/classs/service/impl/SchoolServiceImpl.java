package com.campusbeast.classs.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.classs.entity.School;
import com.campusbeast.classs.mapper.SchoolMapper;
import com.campusbeast.classs.service.SchoolService;
import org.springframework.stereotype.Service;

@Service
public class SchoolServiceImpl extends ServiceImpl<SchoolMapper, School> implements SchoolService {

}