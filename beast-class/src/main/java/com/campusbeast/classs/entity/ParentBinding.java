package com.campusbeast.classs.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_parent_binding")
public class ParentBinding extends BaseEntity {

    private Long parentUserId;

    private Long studentId;

    private String bindCode;

    private Integer status;

}
