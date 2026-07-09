package com.campusbeast.classs.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_score_log")
public class ScoreLog extends BaseEntity {

    private Long studentId;

    private Integer score;

    private String source;

    private String remark;

}
