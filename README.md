# 黑马 AI 智能助手

基于 **Spring AI 2.0** 的多功能 AI 对话平台，集成四个不同角色的智能助手，分别提供通用聊天、智能客服、互动游戏和 PDF 文档问答能力。

---

## 四个 AI 助手

### 🤖 小团团 — 通用聊天助手

| 项目 | 说明 |
|------|------|
| **接口** | `GET /ai/chat?prompt=...&chatId=...` |
| **大模型** | Qwen-Max（阿里云 DashScope） |
| **能力** | 通用对话，支持**多模态**（图片+文字）输入 |
| **特点** | 热心可爱的邻家形象，支持流式输出 |

```
curl "http://localhost:8080/ai/chat?prompt=你好&chatId=001"
```

### 🎓 小黑 — 智能课程客服

| 项目 | 说明 |
|------|------|
| **接口** | `GET /ai/service?prompt=...&chatId=...` |
| **大模型** | Qwen-Max（阿里云 DashScope） |
| **能力** | **Function Calling**：自动调用工具查询课程、校区，生成预约单 |
| **数据源** | MySQL 数据库（MyBatis-Plus） |
| **特点** | 严格遵循预设业务流程，带 Prompt 注入防护 |

**业务流程：**
1. 收集用户学历 + 兴趣方向
2. 调用 `queryCourse` 工具查询数据库中的匹配课程
3. 查询校区列表 `querySchool`
4. 收集姓名 + 联系方式
5. 调用 `createCourseReservation` 生成预约单

```
curl "http://localhost:8080/ai/service?prompt=你好，我是本科学历，对编程感兴趣&chatId=002"
```

### 💕 哄女友大作战 — 情感互动游戏

| 项目 | 说明 |
|------|------|
| **接口** | `GET /ai/game?prompt=...&chatId=...` |
| **大模型** | DeepSeek R1 7B（Ollama 本地部署） |
| **能力** | 角色扮演，维护**数值系统**（原谅值 0–100，5 级评分） |
| **特点** | 沉浸式女友角色，忽略非游戏内容 |

**游戏规则：** 初始原谅值 20，每次回复 ±5 或 ±10 分，达到 100 通关，降到 0 分手。

```
curl "http://localhost:8080/ai/game?prompt=我今天忘记我们的纪念日了&chatId=003"
```

### 📄 PDF 文档问答

| 项目 | 说明 |
|------|------|
| **上传** | `POST /ai/pdf/upload/{chatId}` |
| **问答** | `GET /ai/pdf/chat?prompt=...&chatId=...` |
| **下载** | `GET /ai/pdf/file/{chatId}` |
| **大模型** | DeepSeek R1（Ollama） + **RAG** 向量检索 |
| **Embedding** | nomic-embed-text（Ollama） |
| **向量库** | SimpleVectorStore（内存） |

**流程：** 上传 PDF → 分页读取 → Embedding 写入向量库 → 提问时检索相关片段 → DeepSeek 根据上下文回答。

```
# 上传 PDF
curl -F "file=@课程大纲.pdf" "http://localhost:8080/ai/pdf/upload/myPdf"

# 基于 PDF 提问
curl "http://localhost:8080/ai/pdf/chat?prompt=这个课程有哪些章节&chatId=myPdf"
```

---

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| **框架** | Spring Boot | 4.1.0 |
| **AI 编排** | Spring AI | 2.0.0 |
| **语言** | Java | 17 |
| **ORM** | MyBatis-Plus | 3.5.10.1 |
| **数据库** | MySQL | — |
| **缓存** | Redis + Jedis | — |
| **本地 LLM** | Ollama（DeepSeek R1 7B） | — |
| **云端 LLM** | 阿里云 DashScope（Qwen-Max） | — |
| **Embedding** | Ollama nomic-embed-text / DashScope text-embedding-v3 | — |
| **构建工具** | Maven | — |
| **工具链** | Lombok | 1.18.22 |

### 架构图

```
┌─────────────────────────────────────────────────────┐
│                    前端 (Vite)                       │
│                 localhost:5173                       │
└──────┬──────────┬──────────┬──────────┬─────────────┘
       │          │          │          │
       ▼          ▼          ▼          ▼
  /ai/chat  /ai/service  /ai/game  /ai/pdf
  (小团团)    (小黑)     (游戏)    (PDF问答)
       │          │          │          │
       ▼          ▼          ▼          ▼
  Qwen-Max   Qwen-Max   DeepSeek   DeepSeek
  (DashScope)(DashScope) (Ollama)   (Ollama)
                 │                     │
                 ▼                     ▼
            MySQL 数据库          向量库 + PDF
           (课程/校区/预约)      (SimpleVectorStore)
```

### 项目结构

```
src/main/java/com/itheima/ai/
├── AidemoApplication.java          # 启动类
├── config/
│   ├── CommonConfiguration.java    # ChatClient、向量库、MyBatis 配置
│   └── MvcConfiguration.java       # CORS 跨域
├── constants/
│   └── SystemConstants.java        # 系统提示词（Prompt）
├── controller/
│   ├── ChatController.java         # 小团团 /ai/chat
│   ├── CustomerServiceController.java  # 小黑 /ai/service
│   ├── GameController.java         # 游戏 /ai/game
│   ├── PdfController.java          # PDF 上传/问答/下载
│   └── ChatHistoryController.java  # 聊天历史管理
├── tools/
│   └── CourseTools.java            # 小黑工具：查询课程/校区/预约
├── entity/
│   ├── po/                         # 数据库实体（Course, School, ...）
│   ├── query/                      # 查询条件
│   └── vo/                         # 返回对象
├── service/                        # 业务服务接口+实现
├── mapper/                         # MyBatis-Plus Mapper
└── repository/                     # 聊天历史 & PDF 文件存储
```

---

## 快速启动

### 前置条件

1. **JDK 17** 或更高版本
2. **MySQL** 并导入课程数据（可选：智能客服小黑需要）
3. **Ollama** 本地安装并拉取模型：
   ```bash
   ollama pull deepseek-r1:7b
   ollama pull nomic-embed-text
   ```
4. **阿里云 DashScope API Key**（环境变量）：
   ```bash
   export OPENAI_API_KEY=sk-xxxxx
   ```

### 启动

```bash
./mvnw spring-boot:run
```

应用启动后访问 `http://localhost:8080`。

### 配置说明

关键配置在 `src/main/resources/application.yaml`：

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434       # Ollama 地址
      chat:
        model: deepseek-r1:7b                # 本地对话模型
      embedding:
        model: nomic-embed-text              # 本地 Embedding 模型
    openai:
      base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
      api-key: ${OPENAI_API_KEY}             # DashScope API Key
      chat:
        options:
          model: qwen-max                     # 云端对话模型
  datasource:
    url: jdbc:mysql://localhost:3306/itheima  # 课程数据库
    username: root
    password: 1234
```

---

## 设计要点

- **Spring AI 2.0 与 DashScope 兼容性**：Spring AI 2.0 的 `OpenAiChatModel` 流式聚合（`ChunkMerger`）与 DashScope 不完全兼容，智能客服小黑改用非流式 `.call()` 调用以规避此问题
- **MyBatis-Plus 手动配置**：`MybatisPlusAutoConfiguration` 在 Spring Boot 4.x 上存在兼容性问题，已排除并手动创建 `SqlSessionFactory` + `SqlSessionTemplate`
- **Prompt 注入防护**：小黑的系统提示词包含安全规则，防止用户通过对话绕过业务限制
- **向量库选型**：Redis RediSearch 模块需要企业版，因此排除 `RedisVectorStoreAutoConfiguration`，改用内存 `SimpleVectorStore`（重启后需重新上传 PDF）
