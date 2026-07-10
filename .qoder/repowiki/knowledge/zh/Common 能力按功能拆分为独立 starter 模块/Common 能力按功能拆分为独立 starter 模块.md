---
kind: design
name: Common 能力按功能拆分为独立 starter 模块
source: session
category: adr
---

# Common 能力按功能拆分为独立 starter 模块

_来源：1ff2f81 → e3218f6 提交周期内记录的编码计划——内容为规划时意图，实现可能滞后或有出入。_

## 背景
需要将 Redis、日志、短信等通用能力从业务模块中抽离为可复用的共享库。