package com.campusbeast.task.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campusbeast.task.entity.Task;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {

}