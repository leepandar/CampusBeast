package com.campusbeast.classs.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_class")
public class Classs extends BaseEntity {

    private Long schoolId;

    private Long gradeId;

    private String className;

    private Long teacherId;

    private Long beastId;

}