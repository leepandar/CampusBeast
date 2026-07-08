package com.campusbeast.classs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campusbeast.classs.entity.Student;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StudentMapper extends BaseMapper<Student> {

}