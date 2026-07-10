---
kind: design
name: 基于 TenantLineInnerInterceptor 的多租户方案
source: session
category: adr
---

# 基于 TenantLineInnerInterceptor 的多租户方案

_来源：1ff2f81 → e3218f6 提交周期内记录的编码计划——内容为规划时意图，实现可能滞后或有出入。_

## 背景
项目需要支持多租户隔离，需要在现有模块上增量扩展，不新建独立 tenant 模块。