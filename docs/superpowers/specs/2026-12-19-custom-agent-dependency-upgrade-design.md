# custom-agent 依赖升级设计（2026-12-19）

## 意图

把 `java-agent/custom-agent` 的 Spring AI 依赖升级到最新稳定版，并把它管理的其他依赖版本一起对齐到最新稳定版。只升级依赖，不改功能。

## 范围

- 目标：`java-agent/custom-agent/pom.xml`。
- 不在范围：`spring-ai`、`spring-ai-mcp-server`、`spring-ai-mcp-server-image`、`examples` 等其他模块，它们保持 Boot 4.1.1 + Spring AI 2.0.1 不动。源码逻辑、README、新增测试都不做。

## 版本决定

| 依赖 | 当前 | 目标 | 说明 |
|---|---|---|---|
| Spring Boot parent | 4.1.1 | 4.2.1 | 由 Spring AI 2.1.1 的 starter 显式依赖的基线决定 |
| Spring AI BOM (`spring-ai.version`) | 2.0.1 | 2.1.1 | Maven Central 当前最新稳定版 |
| `maven-enforcer-plugin` | 3.6.3 | 3.7.0 | 最新稳定版 |
| in-scope 的 starter-model-openai、model、client-chat | — | 由 BOM 管理 | 跟随 BOM，无需改动 |
| web、test、lombok | — | 跟随 Boot 4.2.1 | 由 Boot BOM 管理，无需改动 |

## 备选方案

- **A（已选）**：只升 `custom-agent` 全部版本（Boot 4.2.1 + Spring AI 2.1.1 + enforcer 3.7.0），其余模块保持不变。代价：四个模块版本缓存不共用；不与其余模块共用一份 Boot/Spring AI 版本，符合各模块独立选基线的仓库惯例。
- **B**：只升 Spring AI 2.1.1、Boot 留在 4.1.1。Spring AI 2.1.1 的 starter 显式依赖 Boot 4.2.1，enforcer 的 `requireUpperBoundDeps` 可能直接失败或运行期不一致，不选。
- **C**：把同仓库其他三个模块也一起升。范围超出本次请求，不选。

## 做法

1. 编辑 `custom-agent/pom.xml`：parent 版本、`spring-ai.version`、enforcer 插件版本三处，并同步修改提及版本的注释。
2. 运行 `mvn -pl custom-agent -am test-compile` 确认编译通过；若 Spring AI 2.1.1 有 API 变更导致编译失败，按报错做最小适配（仅适配，不重构），并报告改了哪些接口。
3. 运行 `mvn -pl custom-agent -am verify` 确认 enforcer 的 `requireUpperBoundDeps` 通过，且没有引入比传递依赖更低的版本。
4. `git diff` 检查只有 pom.xml 的变更（以及必要的 API 适配），再汇报结果。不提交（用户没有要求提交）。
