# AI Usage Log — TestMu SDET-2

> Per the assessment guidelines, every AI tool used, the task, and what it produced.

| # | Tool | Task | What It Produced | Decision Owned By |
|---|------|------|-------------------|-------------------|
| 1 | Claude (Sonnet) | Scaffold full Maven project structure | Folder layout, pom.xml with all dependencies, all Java source files | Me — reviewed every dependency version, removed unnecessary ones, chose OWNER over Spring for config |
| 2 | Claude (Sonnet) | Generate BasePage and WaitUtils | ThreadLocal DriverManager, explicit wait wrappers, retry logic | Me — chose ThreadLocal over static driver deliberately for parallel safety |
| 3 | Claude (Sonnet) | Generate API test class | REST Assured CRUD + schema + response-time assertions against reqres.in | Me — chose reqres.in as the real public API; designed assertion granularity |
| 4 | Claude (Sonnet) | Generate GitHub Actions pipeline | Matrix strategy for 3 shards, Allure publish to GitHub Pages, Slack notify | Me — chose Option A (CI) over Option B (analytics) because CI provides immediate PR feedback, which has higher daily value for a shipping team |
| 5 | Claude (Sonnet) | Draft test-strategy.md | Risk analysis, coverage rationale, improvement plan | Me — the three risks reflect real patterns I've observed in fast-shipping teams |

All architectural decisions (selector strategy, config approach, parallel model, retry behavior, integration test pattern) were made by me. AI was used for code scaffolding speed, not architectural judgment.
