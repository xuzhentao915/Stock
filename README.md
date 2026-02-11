# AI智能股票分析系统 (Stock Analysis System)

这是一个基于 AI 驱动的现代化股票分析与管理平台，结合了 Spring Boot 后端能力与 Vue 3 前端视觉体验，旨在为用户提供深度的市场洞察。

## 🌟 核心特性

- **AI 智能分析**：集成 SiliconFlow (硅基流动) API，利用大语言模型对股票走势、财务数据进行深度解读。
- **实时数据可视化**：采用现代扁平卡片插画风格，动态展示股票行情、成交量及趋势图表。
- **模型管理**：支持多种预测模型的配置与性能跟踪。
- **响应式设计**：前端基于 Vue 3 + Element Plus 构建，提供极致的流畅交互与视觉美感。
- **安全保障**：集成 Spring Security + JWT 确保用户数据与接口访问安全。

## 🛠️ 技术栈

### 后端 (Backend)
- **框架**：Spring Boot 3.x
- **持久层**：MyBatis-Plus
- **安全**：Spring Security & JWT
- **数据库**：MySQL
- **AI 集成**：SiliconFlow API (硅基流动)

### 前端 (Frontend)
- **框架**：Vue 3 (TypeScript)
- **构建工具**：Vite
- **UI 组件库**：Element Plus
- **状态管理**：Pinia
- **视觉风格**：现代扁平卡片插画风格 (Modern Flat Card Illustration)

## 🚀 快速开始

### 环境依赖
- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.8+

### 运行后端
1. 修改 `src/main/resources/application.properties` 中的数据库配置及 SiliconFlow API Key。
2. 执行 `mvn clean install`。
3. 运行 `StockApplication.java`。

### 运行前端
1. 进入目录：`cd stock-frontend`。
2. 安装依赖：`npm install`。
3. 启动开发服务器：`npm run dev`。

## 🎨 视觉规范
项目严格遵循现代扁平化设计准则：
- **主色调**：`#409EFF` (Primary)
- **语义色**：上涨 `#67C23A` / 下跌 `#F56C6C`
- **字体**：数字部分优先使用 `DIN Alternate`
- **交互**：所有卡片具备 12px-16px 圆角及悬浮提升效果 (Hover Lift)

---
*Created by Gemini CLI*
