# Day 01 — What Spring AI is and the project skeleton

- **Branch:** `day/01`
- **Planned:** 2026-12-12
- **Course section:** `docs/COURSE.md` → Module 0, Day 1

## Done when (from the course)
1. App boots.
2. A `curl` to the OpenAI API with your key returns text.
3. The key is externalized and not in git.

## Decisions
- Repo root = the Gradle root project (`spring-ai/`), not its parent folder.
- Project name is **spring-ai** everywhere: "DevDesk" is renamed in `COURSE.md` and `CLAUDE.md`, module names included (`spring-ai-app`, later `spring-ai-eval`, `spring-ai-mcp-tools`).
- Multi-module Gradle build: root `build.gradle` holds plugin versions and shared settings (group, version, Java 25 toolchain); `spring-ai-app/build.gradle` holds dependencies; shared versions (`springAiVersion`) live in `gradle.properties`.
- Package `com.ronit.springai`; main class `SpringAiApplication`.
- Course file lives at `docs/COURSE.md` (uppercase).
- Existing extra starters (Lombok, DevTools, Validation, Actuator) stay.
- OpenAI key via env var `OPENAI_API_KEY`, set by the developer in the IntelliJ run configuration; `application.properties` falls back to a dummy value so the app boots without it.
- OpenAI properties verified against Spring AI 2.0.3 metadata (e.g. model name is `spring.ai.openai.chat.model`, not 1.x's `chat.options.model`). Model/options are Day 2; only the API key is set today.

## Tasks
Status: ☐ todo · 🔄 done, awaiting review · ✔ reviewed

| # | Task | Owner | Status |
|---|---|---|---|
| 1 | Make `spring-ai/` the git root (move `.git`); verify remote and `day/01` branch | agent | ✔ |
| 2 | Remove `HELP.md`; add `.DS_Store` to `.gitignore`; untrack committed `.DS_Store` | agent | 🔄 |
| 3 | Move `COURSE.md` → `docs/COURSE.md`; update its path in `CLAUDE.md` | agent | 🔄 |
| 4 | Rename DevDesk → spring-ai in `COURSE.md` and `CLAUDE.md` (all spellings, module names); verify with a search | agent | 🔄 |
| 5 | Multi-module build: root `settings.gradle`/`build.gradle` (`spring-ai`), new `spring-ai-app` module, move `src/`, project description | agent | 🔄 |
| 6 | Package `com.ronit.springai`; rename main class and test | agent | 🔄 |
| 7 | Add `spring-ai-starter-model-openai` dependency | agent | 🔄 |
| 8 | `application.properties`: `spring.application.name=spring-ai-app`, `spring.ai.openai.api-key=${OPENAI_API_KEY:dummy-key}` | agent | 🔄 |
| 9 | Build and boot `spring-ai-app` with the dummy key (Done when 1) | agent | 🔄 |
| 10 | Create OpenAI API key and set a spending limit in the OpenAI dashboard | developer | ☐ |
| 11 | Set `OPENAI_API_KEY` in the IntelliJ run configuration (never in a repo file) | developer | ☐ |
| 12 | `curl` the OpenAI API with your key, get text back (Done when 2); agent prepares the command | developer | ☐ |
| 13 | Prove the key is not in git: search working tree and history for key-like strings (Done when 3) | agent | 🔄 |

## After the tasks
- Break it: none for Day 1.
- Spot the bug: one short flawed snippet to review.
- Day end: check Done-when, tick this plan, set "Current day" to Day 2 in `CLAUDE.md`, fill the Day 1 row of the session log in `docs/COURSE.md`, propose commit message → commit, push `day/01`, PR into `master` → on approval merge and tag `day-01`.

## Change log
- 2026-12-12: Plan created. Task 12 owner set to `developer` (option a: agent cannot see an env var that lives only in the IntelliJ run configuration).
- 2026-12-12: Developer asked to run all remaining agent tasks (3-9, 13) in one go instead of one at a time; all marked 🔄 for review together. Developer tasks 10-12 still open.
- 2026-12-12: Task 5: `springAiVersion` moved from root `ext` to `gradle.properties` (root `ext` lookup from a module is deprecated in Gradle 9, an error in Gradle 10).
