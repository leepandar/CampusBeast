package com.campusbeast.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.shop.entity.ShopItem;
import com.campusbeast.shop.entity.ShopOrder;
import com.campusbeast.shop.mapper.ShopItemMapper;
import com.campusbeast.shop.mapper.ShopOrderMapper;
import com.campusbeast.shop.service.ShopService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class ShopServiceImpl extends ServiceImpl<ShopItemMapper, ShopItem> implements ShopService {

    private final ShopOrderMapper shopOrderMapper;

    public ShopServiceImpl(ShopOrderMapper shopOrderMapper) {
        this.shopOrderMapper = shopOrderMapper;
    }

    @Override
    public List<ShopItem> getItemsByClassId(Long classId) {
        LambdaQueryWrapper<ShopItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopItem::getClassId, classId)
                .eq(ShopItem::getStatus, 1)
                .orderByAsc(ShopItem::getSortOrder);
        return list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopOrder buyItem(Long studentId, Long itemId, Integer quantity) {
        ShopItem item = getById(itemId);
        if (item == null) {
            throw new BusinessException(404, "商品不存在");
        }
        if (item.getStatus() != 1) {
            throw new BusinessException(400, "商品已下架");
        }
        // 检查库存
        if (item.getStock() != -1 && item.getStock() < quantity) {
            throw new BusinessException(400, "库存不足");
        }

        int totalPrice = item.getPrice() * quantity;

        // 创建订单
        ShopOrder order = new ShopOrder();
        order.setStudentId(studentId);
        order.setItemId(itemId);
        order.setItemName(item.getName());
        order.setQuantity(quantity);
        order.setTotalPrice(totalPrice);
        order.setStatus(0); // 待发放
        shopOrderMapper.insert(order);

        // 扣减库存
        if (item.getStock() != -1) {
            item.setStock(item.getStock() - quantity);
            updateById(item);
        }

        // 虚拟商品自动发放
        if ("VIRTUAL".equals(item.getItemType())) {
            order.setStatus(1);
            order.setDeliverInfo(item.getVirtualContent());
            shopOrderMapper.updateById(order);
        }

        log.info("学生[{}]购买商品[{}]，花费班币[{}]", studentId, item.getName(), totalPrice);
        return order;
    }

    @Override
    public List<ShopOrder> getOrdersByStudentId(Long studentId) {
        LambdaQueryWrapper<ShopOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopOrder::getStudentId, studentId)
                .orderByDesc(ShopOrder::getCreateTime);
        return shopOrderMapper.selectList(wrapper);
    }

    @Override
    public List<ShopOrder> getOrdersByItemId(Long itemId) {
        LambdaQueryWrapper<ShopOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopOrder::getItemId, itemId)
                .orderByDesc(ShopOrder::getCreateTime);
        return shopOrderMapper.selectList(wrapper);
    }

}
