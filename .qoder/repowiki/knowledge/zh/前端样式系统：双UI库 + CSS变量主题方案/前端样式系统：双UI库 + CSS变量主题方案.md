---
kind: frontend_style
name: 前端样式系统：双UI库 + CSS变量主题方案
category: frontend_style
scope:
    - '**'
source_files:
    - beast-ui/package.json
    - beast-ui/src/main.ts
    - beast-ui/src/style.css
    - beast-ui/vite.config.ts
    - beast-ui/src/layouts/AdminLayout.vue
    - beast-ui/src/layouts/MobileLayout.vue
    - beast-ui/src/views/teacher/dashboard/index.vue
    - beast-ui/src/views/student/home/index.vue
---

## 样式系统概述

CampusBeast 前端采用**双UI组件库 + CSS变量主题**的混合样式策略，分别服务于不同终端场景。

## 核心架构

### 1. 桌面端管理后台 - Element Plus
- **组件库**: `element-plus@^2.14.2` + `@element-plus/icons-vue`
- **适用场景**: 教师管理后台 (`/teacher/*`)、大屏展示 (`/screen/*`)
- **布局模式**: 侧边栏+头部+内容区的经典后台布局
- **样式组织**: 使用 `<style scoped>` 局部样式，通过CSS类名覆盖Element Plus默认样式

### 2. 移动端应用 - Vant 4
- **组件库**: `vant@^4.10.0` (按需引入) + `@vueuse/core`
- **适用场景**: 学生端 (`/student/*`)、家长端 (`/parent/*`)
- **布局模式**: 底部Tab导航 + 顶部导航栏的移动优先设计
- **样式组织**: 响应式最大宽度限制 (`max-width: 480px`)，移动端专用样式

### 3. 全局主题系统
- **CSS变量**: 在 `src/style.css` 中定义完整的主题变量体系
- **暗色模式**: 通过 `prefers-color-scheme: dark` 媒体查询实现自动切换
- **设计令牌**: 统一的色彩、字体、阴影、间距等设计变量
- **响应式断点**: 基于 `1024px` 的平板适配策略

## 关键文件结构

```
beast-ui/src/
├── main.ts                    # 全局样式和组件库导入
├── style.css                  # 全局CSS变量和基础样式
├── layouts/                   # 布局组件
│   ├── AdminLayout.vue        # 桌面端后台布局
│   ├── MobileLayout.vue       # 移动端布局
│   └── ScreenLayout.vue       # 大屏展示布局
├── views/                     # 页面组件（按角色分组）
│   ├── teacher/               # 教师端页面
│   ├── student/               # 学生端页面
│   ├── parent/                # 家长端页面
│   └── screen/                # 大屏工具页面
└── assets/styles/             # 样式资源目录（当前为空）
```

## 样式开发规范

### 组件样式组织
- **Scoped样式**: 所有组件使用 `<style scoped>` 避免样式污染
- **CSS变量优先**: 优先使用 `var(--variable)` 引用设计令牌
- **嵌套语法**: 使用SCSS嵌套语法组织相关样式
- **深度选择器**: 使用 `:deep()` 穿透第三方组件样式

### 响应式设计策略
- **移动优先**: 移动端样式为基础，大屏通过媒体查询增强
- **弹性布局**: 大量使用Flexbox和Grid进行布局
- **容器查询**: 结合 `1024px` 断点进行平板适配

### 主题定制方式
- **CSS变量覆盖**: 通过修改 `:root` 中的变量值实现主题切换
- **暗色模式支持**: 原生CSS `color-scheme` 和媒体查询
- **品牌色统一**: 紫色系主色调 (`#aa3bff`) 贯穿整个应用

## 构建配置

- **Vite配置**: 路径别名 `@` → `/src`，开发服务器代理 `/api` 到后端
- **TypeScript支持**: 完整的TS类型检查和编译配置
- **按需加载**: Vant组件按需引入减少打包体积

## 开发者注意事项

1. **组件库选择**: 桌面端使用Element Plus，移动端使用Vant，不要混用
2. **样式隔离**: 始终使用scoped样式，避免全局样式污染
3. **主题一致性**: 使用CSS变量而非硬编码颜色值
4. **响应式适配**: 考虑移动端和桌面端的差异化体验
5. **图标使用**: 统一使用各组件库提供的图标组件