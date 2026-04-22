# ye-ai-agent（AI 超级智能体项目）

> AI 超级智能体项目做的个人工程：以 **Spring Boot + Spring AI（Alibaba）** 为核心，完成了 **AI 恋爱大师应用 + 具备自主规划/工具调用能力的超级智能体（YeManus）**，并配套了一个 **图片搜索 MCP Server** 与 **Vue3 前端**，可本地完整跑通与演示。

## 项目亮点（我做了什么）

- **AI 恋爱大师（LoveApp）**：支持多轮对话、对话记忆（文件持久化）、SSE 流式输出
- **结构化输出**：生成“恋爱报告”（JSON Schema/实体映射）
- **RAG 知识库问答**：内置恋爱知识 Markdown 文档加载 + 向量检索增强（可扩展到 pgvector / 云知识库）
- **Tool Calling 工具调用**：文件操作、联网搜索、网页抓取、资源下载、终端操作、PDF 生成、任务终止等
- **MCP 接入**：通过 MCP Client 调用外部 MCP Server 能力（本仓库提供图片搜索 MCP Server）
- **超级智能体 YeManus**：基于 Tool Calling 的多步执行（最多 5 步），流式返回执行过程

## 技术栈

`Java 21` `Spring Boot 3.5` `Spring AI` `spring-ai-alibaba-starter` `DashScope` `LangChain4j` `pgvector（可选）` `Knife4j / springdoc-openapi` `Vue 3 + Vite` `SSE` `MCP`

## 快速开始

### 1）环境要求

- JDK 21
- Maven 3.9+（或使用 `mvn`）
- Node.js 16+（建议 18+）
- 可选：PostgreSQL + pgvector（如果你要把向量库落到 pgvector）

### 2）后端启动

后端默认端口 **8126**，接口前缀 **`/api`**（见 `src/main/resources/application.yaml`）。

在项目根目录执行：

```bash
mvn spring-boot:run
```

启动后：

- **健康检查**：`GET http://localhost:8126/api/health`
- **Swagger / Knife4j**：`http://localhost:8126/api/swagger-ui.html`

### 3）本地配置（推荐：application-local.yaml）

项目默认启用 `local` profile（`spring.profiles.active: local`）。建议你创建本地私有配置文件（不要提交到仓库）：

`src/main/resources/application-local.yaml`（示例）

```yaml
spring:
  ai:
    dashscope:
      api-key: ${DASHSCOPE_API_KEY}

# 联网搜索工具（WebSearchTool）
search-api:
  api-key: ${SEARCH_API_KEY}

# 高德地图工具（MapSearchTool，如使用）
gaodemap-api:
  api-key: ${GAODE_API_KEY}

# （可选）pgvector：当你把向量库切到 PgVectorVectorStoreConfig 时再补齐
# spring:
#   datasource:
#     url: ${POSTGRES_URL}
#     username: ${POSTGRES_USERNAME}
#     password: ${POSTGRES_PASSWORD}
```

> 说明：工具的 key 读取位置在 `src/main/java/com/ye/yeaiagent/tools/ToolRegistration.java`。

### 4）前端启动（Vue3）

前端目录：`ye-ai-agent-frontend`

```bash
cd ye-ai-agent-frontend
npm install
npm run dev
```

前端依赖的后端接口（见 `ye-ai-agent-frontend/README.md`）：

- `GET /api/ai/love_app/chat/sse`
- `GET /api/ai/manus/chat`

### 5）图片搜索 MCP Server（可选）

子项目：`ye-image-search-mcp-server`，默认端口 **8127**，并提供 **SSE / stdio** 两种 profile（见其 `application.yaml`、`application-sse.yaml`、`application-stdio.yaml`）。

启动（SSE 模式）：

```bash
cd ye-image-search-mcp-server
mvn spring-boot:run
```

如需 stdio 模式（用于被宿主进程拉起），请切换 profile 并按你的宿主配置启动。

## 接口一览（后端）

后端基址：`http://localhost:8126/api`

- **恋爱大师（同步）**：`GET /ai/love_app/chat/sync?message=...&chatId=...`
- **恋爱大师（SSE / Flux）**：`GET /ai/love_app/chat/sse?message=...&chatId=...`
- **恋爱大师（ServerSentEvent 包装）**：`GET /ai/love_app/chat/server_sent_event?message=...&chatId=...`
- **恋爱大师（SseEmitter）**：`GET /ai/love_app/chat/sse_emitter?message=...&chatId=...`
- **超级智能体 YeManus（SseEmitter）**：`GET /ai/manus/chat?message=...`

## 知识库（RAG）

内置恋爱知识文档在：

- `src/main/resources/document/恋爱常见问题和回答 - 单身篇.md`
- `src/main/resources/document/恋爱常见问题和回答 - 恋爱篇.md`
- `src/main/resources/document/恋爱常见问题和回答 - 已婚篇.md`

你可以在此基础上继续扩充领域知识，或切换到 pgvector 持久化向量库。

## 项目结构

```text
ye-ai-agent
├── src/main/java/com/ye/yeaiagent
│   ├── agent        # 智能体（YeManus / ToolCallAgent / ReActAgent）
│   ├── app          # 业务应用（LoveApp）
│   ├── advisor      # Spring AI Advisors（日志等）
│   ├── chatmemory   # 对话记忆（文件等）
│   ├── controller   # Web 接口（AiController / HealthController）
│   ├── rag          # RAG/向量库/文档加载
│   ├── tools        # Tool Calling 工具集合
│   └── config       # Web 配置（CORS 等）
├── src/main/resources
│   ├── application.yaml
│   └── document
├── ye-ai-agent-frontend            # Vue3 前端
└── ye-image-search-mcp-server      # 图片搜索 MCP Server
```


