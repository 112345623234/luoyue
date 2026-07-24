# 校园跑腿系统 - 前端样式指南

## 概述

本指南定义了整个前端应用的设计系统、样式规范和最佳实践。遵循这些规范可以确保整个应用的视觉一致性和代码可维护性。

---

## 📚 目录

1. [色彩系统](#色彩系统)
2. [字体系统](#字体系统)
3. [间距系统](#间距系统)
4. [圆角和阴影](#圆角和阴影)
5. [页面布局](#页面布局)
6. [组件规范](#组件规范)
7. [最佳实践](#最佳实践)
8. [常见问题](#常见问题)

---

## 色彩系统

### 主色调

主要用于按钮、链接、强调信息等。

```scss
@import '@/styles/design-system.scss';

// 蓝色主色系
$color-primary: #0089ff;           // 主色
$color-primary-light: #55c7ff;     // 浅色
$color-primary-lighter: #afebff;   // 更浅
$color-primary-lightest: #dbfcff;  // 最浅
$color-primary-dark: #0087cc;      // 深色
```

### 功能色系

#### 成功色（绿色）
用于成功提示、正确操作等。
- `$color-success`: #0d9461（主色）
- `$color-success-light`: #70c095（浅色）
- `$color-success-lighter`: #d3efe3（背景）
- `$color-success-lightest`: #f5faf8（极浅）

#### 警告色（橙色）
用于警告、待处理状态等。
- `$color-warning`: #ff9f40（主色）
- `$color-warning-light`: #ffbb82（浅色）
- `$color-warning-lighter`: #ffebcd（背景）
- `$color-warning-lightest`: #fffaf0（极浅）

#### 错误色（红色）
用于错误提示、失败操作等。
- `$color-error`: #f03f3f（主色）
- `$color-error-light`: #ff8080（浅色）
- `$color-error-lighter`: #ffdcdc（背景）
- `$color-error-lightest`: #fff5f5（极浅）

### 中性色（灰度）

用于文字、背景、边框等。

| 变量 | 十六进制 | 用途 |
|-----|---------|------|
| `$color-gray-50` | #f9fafb | 背景浅色 |
| `$color-gray-100` | #f3f4f6 | 背景色 |
| `$color-gray-200` | #e5e7eb | 边框、分割线 |
| `$color-gray-300` | #d1d5db | 禁用状态 |
| `$color-gray-400` | #9ca3af | 次要文本 |
| `$color-gray-500` | #6b7280 | 辅助文本 |
| `$color-gray-600` | #4b5563 | 主要文本 |
| `$color-gray-700` | #374151 | 加强文本 |
| `$color-gray-900` | #111827 | 正文 |

### 色彩使用示例

```vue
<template>
  <!-- 主色按钮 -->
  <t-button theme="primary">主要操作</t-button>
  
  <!-- 成功状态 -->
  <t-tag theme="success">成功</t-tag>
  
  <!-- 文字颜色 -->
  <view class="text-primary">主要信息</view>
  <view class="text-gray-600">次要信息</view>
  <view class="text-gray-500">辅助信息</view>
</template>
```

---

## 字体系统

### 文本层级

遵循严格的字体大小和权重层级，确保信息优先级清晰。

#### 标题系列

| 等级 | 名称 | 大小 | 权重 | 用途 |
|-----|------|------|------|------|
| H1 | 大标题 | 28px | 700 | 页面标题 |
| H2 | 小标题 | 24px | 700 | 模块标题 |
| H3 | 模块标题 | 20px | 600 | 卡片分组 |
| H4 | 卡片标题 | 18px | 600 | 卡片标题 |

#### 正文系列

| 等级 | 名称 | 大小 | 权重 | 用途 |
|-----|------|------|------|------|
| Body | 正文 | 16px | 400 | 默认文本内容 |
| Body-SM | 小正文 | 14px | 400 | 列表项文本 |
| Caption | 辅助文本 | 12px | 400 | 标签、说明文字 |
| Caption-SM | 极小文本 | 11px | 400 | 时间戳、备注 |

### 字体使用示例

```vue
<template>
  <!-- 使用 Tailwind 类名 -->
  <view class="text-h3 font-bold">模块标题</view>
  <view class="text-body">正文内容</view>
  <view class="text-caption text-gray-500">辅助说明</view>
  
  <!-- 或使用 SCSS 混入 -->
  <style scoped lang="scss">
  .my-title {
    @extend %font-h3;
    color: $color-gray-900;
  }
  
  .my-text {
    @extend %font-body;
    color: $color-gray-700;
  }
  </style>
</template>
```

### 重要规则

❌ **不要**：混用不同层级的字体
```vue
<!-- 错误示例 -->
<view class="text-lg font-bold">标题</view>  <!-- 应该使用 text-h3 -->
<view class="text-xs">描述</view>           <!-- 应该使用 text-caption -->
```

✅ **应该**：遵循层级系统
```vue
<!-- 正确示例 -->
<view class="text-h3">标题</view>
<view class="text-body-sm">描述</view>
<view class="text-caption text-gray-500">辅助信息</view>
```

---

## 间距系统

基于 8px 的间距系统，确保布局的规律性和一致性。

| 变量 | 像素 | 用途 |
|-----|------|------|
| `$space-xs` | 2px | 极小间距（元素间） |
| `$space-sm` | 4px | 小间距 |
| `$space-md` | 8px | 中小间距 |
| `$space-lg` | 12px | 中间距（默认） |
| `$space-xl` | 16px | 中大间距 |
| `$space-2xl` | 24px | 大间距 |
| `$space-3xl` | 32px | 加大间距 |
| `$space-4xl` | 40px | 特大间距 |

### 间距使用示例

```vue
<template>
  <!-- 卡片边距 -->
  <view class="p-xl">内容</view>           <!-- padding: 16px -->
  
  <!-- 组件间距 -->
  <view class="mb-lg">标题</view>         <!-- margin-bottom: 12px -->
  <view class="mt-lg">内容</view>         <!-- margin-top: 12px -->
  
  <!-- 间距组合 -->
  <view class="px-xl py-lg">文本</view>  <!-- 水平16px，纵向12px -->
</template>
```

### 常见间距规则

- **页面内边距**: `px-xl py-lg` 或 `p-xl`
- **卡片内边距**: `px-xl py-lg`
- **列表项间距**: `mb-lg`
- **元素组间距**: `mt-2xl`

---

## 圆角和阴影

### 圆角系统

| 变量 | 像素 | 用途 |
|-----|------|------|
| `$radius-none` | 0px | 无圆角 |
| `$radius-xs` | 2px | 极小圆角（输入框） |
| `$radius-sm` | 4px | 小圆角 |
| `$radius-md` | 6px | 中小圆角 |
| `$radius-lg` | 8px | 中圆角（卡片） |
| `$radius-xl` | 12px | 中大圆角 |
| `$radius-2xl` | 16px | 大圆角 |

### 阴影系统

| 变量 | 用途 |
|-----|------|
| `$shadow-none` | 无阴影 |
| `$shadow-xs` | 极小阴影 |
| `$shadow-sm` | 小阴影（卡片） |
| `$shadow-md` | 中阴影 |
| `$shadow-lg` | 大阴影 |
| `$shadow-xl` | 超大阴影 |

### 使用示例

```vue
<template>
  <!-- 基础卡片 -->
  <view class="bg-white rounded-lg shadow-sm p-xl">
    卡片内容
  </view>
  
  <!-- 输入框 -->
  <input type="text" class="rounded-xs border border-gray-200" />
  
  <!-- 带阴影的容器 -->
  <view class="shadow-md rounded-xl p-2xl">
    浮动内容
  </view>
</template>
```

---

## 页面布局

### 标准页面结构

```vue
<template>
  <!-- 页面容器（使用类组件） -->
  <view class="min-h-screen bg-gray-50 px-xl py-lg">
    <!-- 页头区域 -->
    <view class="mb-lg">
      <view class="text-h3 font-bold text-gray-900">页面标题</view>
      <view class="mt-sm text-caption text-gray-500">页面说明</view>
    </view>
    
    <!-- 主要内容区域 -->
    <view class="space-y-lg">
      <!-- 内容卡片 -->
      <view class="bg-white rounded-lg shadow-sm p-xl">
        卡片内容
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
@import '@/styles/design-system.scss';
</style>
```

### 页头组件模式

```vue
<template>
  <view class="page-header mb-lg">
    <text class="page-header__title">页面标题</text>
    <text class="page-header__subtitle">页面说明</text>
  </view>
</template>
```

### 卡片组件模式

```vue
<template>
  <!-- 基础卡片 -->
  <view class="card">
    卡片内容
  </view>
  
  <!-- 中等卡片 -->
  <view class="card card--md">
    卡片内容
  </view>
  
  <!-- 紧凑卡片 -->
  <view class="card card--compact">
    卡片内容
  </view>
</template>
```

---

## 组件规范

### 按钮规范

```vue
<template>
  <!-- 主要按钮 -->
  <t-button theme="primary" block>确认</t-button>
  
  <!-- 成功按钮 -->
  <t-button theme="success" block>成功</t-button>
  
  <!-- 警告按钮 -->
  <t-button theme="warning" block>警告</t-button>
  
  <!-- 文字按钮 -->
  <t-button variant="text">更多操作</t-button>
</template>

<style scoped lang="scss">
// 始终保持一致的高度和间距
.t-button {
  height: 44px;
  border-radius: $radius-md;
}
</style>
```

### 标签规范

```vue
<template>
  <!-- 主题标签 -->
  <t-tag theme="primary" variant="light">进行中</t-tag>
  
  <!-- 成功标签 -->
  <t-tag theme="success" variant="light">成功</t-tag>
  
  <!-- 小号标签 -->
  <t-tag size="small">标签</t-tag>
</template>
```

### 表单规范

```vue
<template>
  <t-form :data="formData">
    <!-- 表单项间距统一 -->
    <t-form-item label="字段名" name="field">
      <t-input
        placeholder="请输入"
        borderless
        @change="({ value }) => (formData.field = value)"
      />
    </t-form-item>
  </t-form>
</template>

<style scoped lang="scss">
@import '@/styles/design-system.scss';

:deep(.t-form-item) {
  margin-bottom: $space-2xl;
}

:deep(.t-input) {
  border-radius: $radius-md;
  border: 1px solid $color-gray-200;
  
  &:focus {
    border-color: $color-primary;
  }
}
</style>
```

---

## 最佳实践

### ✅ 推荐做法

1. **使用 Tailwind 类名**
   ```vue
   <view class="text-h3 text-gray-900 font-bold">标题</view>
   ```

2. **遵循间距规范**
   ```vue
   <view class="p-xl mb-lg">内容</view>
   ```

3. **复用卡片组件**
   ```vue
   <view class="card">内容</view>
   ```

4. **统一色彩使用**
   ```vue
   <view class="text-primary">主要信息</view>
   <view class="text-gray-500">辅助信息</view>
   ```

5. **在 SCSS 中使用变量**
   ```scss
   <style scoped lang="scss">
   @import '@/styles/design-system.scss';
   
   .my-element {
     padding: $space-xl;
     background-color: $color-gray-50;
     border-radius: $radius-lg;
   }
   </style>
   ```

### ❌ 避免做法

1. **不要硬编码颜色**
   ```vue
   <!-- ❌ 错误 -->
   <view style="color: #0089ff; font-size: 18px;">不要这样</view>
   ```

2. **不要混合间距规范**
   ```vue
   <!-- ❌ 错误 -->
   <view class="p-4 m-5 mb-10">混乱的间距</view>
   ```

3. **不要使用任意大小的字体**
   ```vue
   <!-- ❌ 错误 -->
   <view class="text-15px">不标准的大小</view>
   ```

4. **不要创建自定义的阴影和圆角**
   ```scss
   <!-- ❌ 错误 -->
   .box {
     box-shadow: 0 2px 5px rgba(0,0,0,0.2);
     border-radius: 7px;
   }
   ```

---

## 常见问题

### Q1: 如何添加新的颜色？

**A**: 在 `src/styles/design-system.scss` 中添加变量和相应的 Tailwind 配置。

```scss
// 在 design-system.scss 中
$color-custom: #xxxxx;

// 在 tailwind.config.ts 的 colors 中
custom: {
  DEFAULT: 'rgb(...)',
  light: 'rgb(...)',
}
```

### Q2: 如何在组件中使用设计系统变量？

**A**: 在 `<style>` 块中导入 `design-system.scss`：

```vue
<style scoped lang="scss">
@import '@/styles/design-system.scss';

.my-component {
  padding: $space-xl;
  color: $color-gray-700;
}
</style>
```

### Q3: 为什么某些页面样式不一致？

**A**: 检查是否使用了硬编码的样式而不是设计系统变量。使用编辑器搜索功能查找：
- `style="`（内联样式）
- 未经过变量的颜色值
- 非标准的间距值

### Q4: 如何处理响应式设计？

**A**: 使用 Tailwind 的响应式前缀（目前主要专注移动端，可扩展）：

```vue
<view class="px-lg md:px-2xl">内容</view>
```

### Q5: 字体是否支持国际化？

**A**: 当前使用系统默认字体栈，支持中英文混合。如需特定字体，在 `uni.scss` 中修改 `font-family`。

---

## 变更日志

### v1.0.0 (2026-05)

- ✨ 初始化设计系统
- 📝 定义色彩、字体、间距规范
- 🎨 创建组件样式规范
- 📚 编写完整的样式指南

---

## 相关文件

- **设计系统定义**: `src/styles/design-system.scss`
- **全局样式**: `src/uni.scss`
- **Tailwind 配置**: `tailwind.config.ts`
- **项目配置**: `vite.config.ts`

---

## 联系与反馈

如有样式规范相关的问题或建议，请提出 Issue 或联系开发团队。

---

**最后更新**: 2026年5月
