---
kind: design
name: 新建 beast-shop 微服务承载小卖部与抽奖业务
source: session
category: adr
---

# 新建 beast-shop 微服务承载小卖部与抽奖业务

_来源：e3218f6 → f21d23c 提交周期内记录的编码计划——内容为规划时意图，实现可能滞后或有出入。_

**状态：** accepted

## 背景
现有 9 个后端微服务（gateway/auth/user/class/pet/task/story/ai）未覆盖小卖部购买、积分消耗型抽奖等激励类业务，且这些功能涉及独立的订单、配置、记录表，需要独立的数据域与服务边界。

## 决策驱动
- 业务领域隔离（商品/订单/抽奖与教学管理解耦）
- 端口与部署独立（8087）便于单独扩缩容
- 复用既有 common 组件（MyBatis-Plus/Redis/Nacos）降低重复建设

## 备选方案
- **在 beast-class 中新增 shop/lottery 包** _（已否决）_ — 优点：无需新模块注册、依赖简单；缺点：教学管理与游戏化激励混在一个服务，职责不清；后续扩展时 class 服务膨胀
- **新建 beast-shop 独立微服务** — 优点：清晰的服务边界、独立端口与数据域、可独立演进；缺点：需额外维护一个 Spring Boot 应用、Gateway 路由与 Nacos 注册

## 决策
新建 beast-shop 微服务（端口 8087），通过 Gateway 的 shop-route 和 lottery-route 暴露 /api/shop/** 与 /api/lottery/**，内部使用 MyBatis-Plus + Redis + Druid，提供 ShopController 与 LotteryController。

## 影响
多了一个需要独立启动与监控的微服务；其他服务通过 Feign（ShopFeignClient）或 REST 调用其接口，增加了跨服务调用的网络开销与一致性成本。