package com.campusbeast.shop.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_shop_order")
public class ShopOrder extends BaseEntity {

    private Long studentId;

    private Long itemId;

    private String itemName;

    private Integer quantity;

    private Integer totalPrice;

    private Integer status;

    private String deliverInfo;

}
