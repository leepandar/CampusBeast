---
kind: design
name: 前端采用单 Vue 3 项目按角色划分三套布局
source: session
category: adr
---

# 前端采用单 Vue 3 项目按角色划分三套布局

_来源：e3218f6 → f21d23c 提交周期内记录的编码计划——内容为规划时意图，实现可能滞后或有出入。_

**状态：** accepted

## 背景
系统同时面向教师（后台管理）、学生与家长（移动端）、课堂大屏三种截然不同的交互场景，需要不同的 UI 框架与导航模式。

## 决策驱动
- 统一代码仓库与构建流程
- 共享 API 封装与工具函数
- 不同终端用不同 UI 库（Element Plus vs Vant）

## 备选方案
- **拆分为三个独立前端项目（teacher-ui / student-app / screen-ui）** _（已否决）_ — 优点：技术栈完全解耦，可按端独立发布；缺点：重复的 axios 封装、路由守卫、登录逻辑；构建与 CI 复杂度翻倍
- **单一 beast-ui 项目内按 views/teacher、views/student、views/parent、views/screen 划分，配合 AdminLayout/MobileLayout/ScreenLayout 三套布局** — 优点：共享请求层、状态管理、工具函数；一次构建产物包含所有端；缺点：打包体积包含三方库（Element Plus + Vant + ECharts）；路由守卫需按角色分流

## 决策
新建 beast-ui 单项目，使用 Vue 3 + Vite + TypeScript，教师端走 Element Plus + AdminLayout，学生/家长端走 Vant 4 + MobileLayout，课堂工具走 ScreenLayout 全屏布局，通过路由守卫按用户角色分发到对应视图。

## 影响
构建产物更大但部署更简单；未来若某端需求差异极大，可考虑从该单体中拆分出独立子项目。