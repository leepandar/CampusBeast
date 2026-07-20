package com.campusbeast.classs.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_student")
public class Student extends BaseEntity {

    private Long userId;

    private Long classId;

    private String studentName;

    private String studentNo;

    private Integer score;

    private Integer coin;

    private Integer growthValue;

    private String bindCode;

}