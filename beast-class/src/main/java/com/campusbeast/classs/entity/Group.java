package com.campusbeast.classs.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_group")
public class Group extends BaseEntity {

    private Long classId;

    private String groupName;

    private Long beastId;

    private String avatar;

    private Integer totalScore;

}
