# solon-ai-embedded-examples

[solon-ai & solon-ai-mcp & solon-ai-flow & solon-ai-agent & solon-ai-harness](../../../../opensolon/solon-ai) 同时支持：java8、java11、java17、java21、java25（java8+）

本示例项目会经常更新，建议经常同步。

### 说明

示例内容包括：

* llm（需要修改 llm/_Constants 下的常量配置，否则启动会出错）
  * chatModel 基本使用，及单测
  * tool call 基本使用，及单测
  * skills（solon ai skills）基本使用及单测
  * rag 基本使用，及单测（embeddingModel，repository，splitter）
* mcp （含 sse, streamable 示例；支持 MCP_2025_03_26 协议）
  * server 基本使用（需要 solon 容器支持）
  * client 基本使用，及单测
* agent（ReActAgent 基本使用，及单测）
* harness（solon-ai-harness-core：内部知识库 + 业务查询助手）
  * 知识库：`src/main/resources/kb/` 以只读方式挂载为 `@kb`
  * 工具：只开放只读检索工具（ls/read/grep/glob），不开放 bash、write、edit
  * 业务：通过 `HarnessExtension` 把宿主的业务工具（`OrderTools`）挂到智能体上
  * 接口：`/harness/call`、`/harness/stream`（参数：sessionId、prompt）
  * 引擎组装见 `webapp/harness/HarnessSupport`（各模块相同），各框架只差 `HarnessConfig` 与 `HarnessController`

### 示例

| 示例                          | 说明                |
|-----------------------------|-------------------|
| solon-ai-in-jfinal          |                   |
| solon-ai-in-jfinal-newstyle |                   |
| solon-ai-in-quarkus         |                   |
| solon-ai-in-solon           |                   |
| solon-ai-in-springboot2     |                   |
| solon-ai-in-springboot3     |                   |
| solon-ai-in-springboot4     |                   |
| solon-ai-in-springmvc       |                   |
| solon-ai-in-vertx           | 没有 agent、harness 示例 |
|                             |                   | 
| solon-ai-in-webflux2-llm    | 只有 llm 示例（没有 mcp） |
| solon-ai-in-webflux3-llm    | 只有 llm 示例（没有 mcp） |
| solon-ai-in-webflux4-llm    | 只有 llm 示例（没有 mcp） |
