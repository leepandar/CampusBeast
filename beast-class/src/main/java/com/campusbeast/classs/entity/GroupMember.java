package com.campusbeast.classs.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_group_member")
public class GroupMember extends BaseEntity {

    private Long groupId;

    private Long studentId;

}
