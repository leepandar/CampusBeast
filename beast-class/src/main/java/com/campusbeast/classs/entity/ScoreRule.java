package com.campusbeast.classs.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_score_rule")
public class ScoreRule extends BaseEntity {

    private Long classId;

    private String name;

    private Integer score;

    private String category;

    private String icon;

    private String applicableRole;

    private Integer status;

    private Integer sortOrder;

}
