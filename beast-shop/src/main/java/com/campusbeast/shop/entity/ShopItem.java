package com.campusbeast.shop.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_shop_item")
public class ShopItem extends BaseEntity {

    private Long classId;

    private String name;

    private String description;

    private String icon;

    private Integer price;

    private Integer stock;

    private String itemType;

    private String virtualContent;

    private Integer status;

    private Integer sortOrder;

}
