---
kind: design
name: 将 beast-common 拆分为 core/mybatis/feign 三个子模块
source: session
category: adr
---

# 将 beast-common 拆分为 core/mybatis/feign 三个子模块

_来源：70cbcf5 → 1ff2f81 提交周期内记录的编码计划——内容为规划时意图，实现可能滞后或有出入。_

**状态：** accepted

## 背景
beast-common 作为单体共享库承载了实体、响应、异常、工具类、MyBatis-Plus 配置、Feign 客户端等所有横切能力，导致业务模块引入时产生不必要的依赖膨胀（例如仅用工具类的 beast-ai 也被拉入 MyBatis 和 Feign 依赖）。

## 决策驱动
- 按需引入减少依赖体积
- 明确各层职责边界
- 保持现有包路径不变避免大规模重构

## 备选方案
- **维持单一 beast-common 模块** — 优点：改动最小，无需调整各模块 pom；缺点：所有业务模块都携带完整依赖；新增能力会污染不需要的模块
- **拆分为 core / mybatis / feign 三子模块** — 优点：beast-ai 只引 core，beast-user 只引 core+mybatis，beast-auth 全引；依赖最小化；后续可继续按能力拆分；缺点：需要更新根 POM 和各业务模块的 dependencyManagement 与依赖声明

## 决策
将 beast-common 改造为 packaging=pom 的父模块，拆出 beast-common-core（entity/response/exception/util）、beast-common-mybatis（MP 配置 + 全局异常处理）、beast-common-feign（Feign 客户端 + Fallback），各业务模块按需引入对应子模块。

## 影响
编译期依赖更清晰，构建更快；但每个新公共能力都需要评估是否应新建独立子模块，避免再次形成大泥球。scanBasePackages 保持不变，迁移成本可控。