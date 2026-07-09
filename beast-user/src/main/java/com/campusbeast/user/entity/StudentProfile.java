package com.campusbeast.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学生档案（beast-user 模块冗余视图，用于家长绑定等场景）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_student")
public class StudentProfile extends BaseEntity {

    private Long userId;

    private Long classId;

    private String studentName;

    private String studentNo;

    private Integer score;

    private Integer coin;

    private Integer growthValue;

    private String bindCode;

}
