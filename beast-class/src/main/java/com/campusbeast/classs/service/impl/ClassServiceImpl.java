package com.campusbeast.classs.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.classs.entity.Classs;
import com.campusbeast.classs.mapper.ClassMapper;
import com.campusbeast.classs.service.ClassService;
import org.springframework.stereotype.Service;

@Service
public class ClassServiceImpl extends ServiceImpl<ClassMapper, Classs> implements ClassService {

}