package com.campusbeast.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusbeast.shop.entity.ShopItem;
import com.campusbeast.shop.entity.ShopOrder;

import java.util.List;

public interface ShopService extends IService<ShopItem> {

    List<ShopItem> getItemsByClassId(Long classId);

    ShopOrder buyItem(Long studentId, Long itemId, Integer quantity);

    List<ShopOrder> getOrdersByStudentId(Long studentId);

    List<ShopOrder> getOrdersByItemId(Long itemId);

}
