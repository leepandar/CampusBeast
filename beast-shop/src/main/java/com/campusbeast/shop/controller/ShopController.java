package com.campusbeast.shop.controller;

import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import com.campusbeast.shop.entity.ShopItem;
import com.campusbeast.shop.entity.ShopOrder;
import com.campusbeast.shop.service.ShopService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shop")
public class ShopController {

    private final ShopService shopService;

    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("/item/list")
    public R<List<ShopItem>> list(@RequestParam Long classId) {
        List<ShopItem> items = shopService.getItemsByClassId(classId);
        return R.success(items);
    }

    @GetMapping("/item/{id}")
    public R<ShopItem> getById(@PathVariable Long id) {
        ShopItem item = shopService.getById(id);
        if (item == null) {
            throw new BusinessException(404, "商品不存在");
        }
        return R.success(item);
    }

    @PostMapping("/item")
    public R<ShopItem> create(@Validated @RequestBody CreateItemRequest request) {
        ShopItem item = new ShopItem();
        item.setClassId(request.getClassId());
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setIcon(request.getIcon());
        item.setPrice(request.getPrice());
        item.setStock(request.getStock() != null ? request.getStock() : -1);
        item.setItemType(request.getItemType());
        item.setVirtualContent(request.getVirtualContent());
        item.setStatus(1);
        item.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        shopService.save(item);
        return R.success("商品创建成功", item);
    }

    @PutMapping("/item/{id}")
    public R<ShopItem> update(@PathVariable Long id, @RequestBody UpdateItemRequest request) {
        ShopItem item = shopService.getById(id);
        if (item == null) {
            throw new BusinessException(404, "商品不存在");
        }
        if (request.getName() != null) item.setName(request.getName());
        if (request.getDescription() != null) item.setDescription(request.getDescription());
        if (request.getIcon() != null) item.setIcon(request.getIcon());
        if (request.getPrice() != null) item.setPrice(request.getPrice());
        if (request.getStock() != null) item.setStock(request.getStock());
        if (request.getStatus() != null) item.setStatus(request.getStatus());
        if (request.getSortOrder() != null) item.setSortOrder(request.getSortOrder());
        shopService.updateById(item);
        return R.success("商品更新成功", item);
    }

    @DeleteMapping("/item/{id}")
    public R<Void> delete(@PathVariable Long id) {
        shopService.removeById(id);
        return R.success("商品删除成功");
    }

    @PostMapping("/buy")
    public R<ShopOrder> buy(@Validated @RequestBody BuyRequest request) {
        ShopOrder order = shopService.buyItem(request.getStudentId(), request.getItemId(), request.getQuantity());
        return R.success("购买成功", order);
    }

    @GetMapping("/order/student/{studentId}")
    public R<List<ShopOrder>> ordersByStudent(@PathVariable Long studentId) {
        return R.success(shopService.getOrdersByStudentId(studentId));
    }

    @GetMapping("/order/item/{itemId}")
    public R<List<ShopOrder>> ordersByItem(@PathVariable Long itemId) {
        return R.success(shopService.getOrdersByItemId(itemId));
    }

    @Data
    public static class CreateItemRequest {
        @NotNull(message = "班级ID不能为空")
        private Long classId;
        @NotBlank(message = "商品名称不能为空")
        private String name;
        private String description;
        private String icon;
        @NotNull(message = "价格不能为空")
        private Integer price;
        private Integer stock;
        @NotBlank(message = "商品类型不能为空")
        private String itemType;
        private String virtualContent;
        private Integer sortOrder;
    }

    @Data
    public static class UpdateItemRequest {
        private String name;
        private String description;
        private String icon;
        private Integer price;
        private Integer stock;
        private Integer status;
        private Integer sortOrder;
    }

    @Data
    public static class BuyRequest {
        @NotNull(message = "学生ID不能为空")
        private Long studentId;
        @NotNull(message = "商品ID不能为空")
        private Long itemId;
        private Integer quantity = 1;
    }

}
