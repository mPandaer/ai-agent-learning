# custom-agent 依赖升级 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 把 `java-agent/custom-agent` 的 Spring Boot 升到 4.2.1、Spring AI 升到 2.1.1、enforcer 插件升到 3.7.0，其余模块不动。

**Architecture:** 纯版本号修改，单任务完成；编译与 enforcer 校验作为验收，必要时做最小 API 适配。

**Tech Stack:** Maven 3.9、Spring Boot 4.2.1 parent、Spring AI BOM 2.1.1、maven-enforcer-plugin 3.7.0。

**Spec:** `docs/superpowers/specs/2026-12-19-custom-agent-dependency-upgrade-design.md`

## Global Constraints

- 只改 `java-agent/custom-agent/` 下的文件；其他模块的 pom 不动。
- Spring AI 目标版本 `2.1.1`；Spring Boot parent 目标版本 `4.2.1`；enforcer 插件目标版本 `3.7.0`。
- 不改功能逻辑；无测试源码，不新增测试。
- 完成后提交（用户明确要求）。

## Review Focus

- `custom-agent/pom.xml` 中所有提到 4.1.1 / 2.0.1 的注释与版本号保持一致，不留过期说明。
- 若 2.1.1 有 API 变更导致编译失败，只做报错处的最小适配，并记录改了什么。
- enforcer `requireUpperBoundDeps` 必须通过，确认版本调解不选到比传递依赖更低的版本。
- `git status` 确认没有把其他模块或 target 产物带入提交。

---

### Task 1: 升级版本号并验证

**Files:**
- Modify: `java-agent/custom-agent/pom.xml`（parent 版本、`spring-ai.version`、enforcer 插件版本及注释）

**Interfaces:**
- Consumes: 无
- Produces: 编译通过的 `custom-agent` 模块，以及通过 enforcer 校验的依赖收敛结果

- [ ] **Step 1: 修改版本号与注释**

`pom.xml`：
- `<parent>` 下 `spring-boot-starter-parent` 版本 `4.1.1` → `4.2.1`
- `<spring-ai.version>2.0.1</spring-ai.version>` → `<spring-ai.version>2.1.1</spring-ai.version>`
- `maven-enforcer-plugin` `<version>3.6.3</version>` → `<version>3.7.0</version>`
- 同步更新头尾两处注释中提到的版本号。

- [ ] **Step 2: 编译**

Run: `cd java-agent && mvn -pl custom-agent -am test-compile`
Expected: `BUILD SUCCESS`。若因 Spring AI 2.1 API 变更失败，按报错最小适配后重跑。

- [ ] **Step 3: enforcer 校验**

Run: `cd java-agent && mvn -pl custom-agent -am verify`
Expected: `BUILD SUCCESS`，`requireUpperBoundDeps` 通过。

- [ ] **Step 4: 检查改动范围并提交**

Run: `git status --short && git diff -- java-agent/custom-agent/pom.xml`
Expected: 仅 `java-agent/custom-agent/pom.xml`（及必要的 Java 适配）被修改。

```bash
git add java-agent/custom-agent/pom.xml java-agent/custom-agent/src
git commit -m "⬆️ chore(custom-agent): 升级 Spring Boot 4.2.1、Spring AI 2.1.1 与 enforcer 3.7.0"
```
