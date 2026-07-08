package com.campusbeast.classs.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_student_growth_log")
public class StudentGrowthLog extends BaseEntity {

    private Long studentId;

    private String changeType;

    private Integer changeValue;

    private Integer beforeValue;

    private Integer afterValue;

    private String source;

    private String remark;

}
