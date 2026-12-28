# spring-ai — learning project

Spring AI course project. Source of truth for the curriculum: `docs/COURSE.md`.
Stack: Java 21+, Spring Boot 4.x, Spring AI 2.0.x, Gradle, Docker.
Models: OpenAI by default. Local models (Docker Model Runner or native Ollama) only on days where a concept needs them.
Modules and infra are created only on the day that first needs them, never earlier.

## Who I am
Ronit. Java/Spring Boot engineer, new to Spring AI. I am here to LEARN, not to get a finished project.
Concepts are taught in Claude chat. This CLI is for building. Do not re-teach theory here unless I ask.
Always explain what you write or review.

## Current day
Day 7

## Open TODOs
- Day 6 real-model check (deferred, needs my OpenAI key and Docker Model Runner with `ai/llama3.2`):
  name remembered across turns; two emails never see each other's history; conversation continues
  after a restart; one compaction (summary row in history, facts kept over a second one); Jaeger trace
  of a compaction turn. Remove this item once done.

## Rules that always apply
- Never put secrets in git. API keys come from env vars.
- Work only on the current day. No work on later days, no maps of later days.
- Define any jargon term before using it. Keep explanations short, with a tiny example first.
- Walk through any config or code you write line by line.
- No unit or integration tests for now. Do not write any; verify by building, running the app and calling it.

## Daily workflow

### 1. Planning (before any code is touched)
When I say "plan Day N":
1. Read the Day N section of `docs/COURSE.md` and look at the current repo state.
2. Always wait for my drfat plan first. Analyse it, then discuss open questions with me.
3. Now break the plan into small sequential tasks and show them to me in the chat as a table
   (task, owner). Do not create the plan file yet.
4. Owner is `developer` (I code it) or `agent` (you code it). I fill or confirm every Owner.
   Default for `agent`: creating files, interfaces, DTOs/records, config, fake data,
   test scaffolding, repetitive wiring.
   Exception: if an `agent` task touches what I should learn today (the day's "Learn" items),
   STOP, tell me which task and why, and propose moving it to `developer`. Wait for my decision.
5. Do not create the plan until every task has an Owner.
6. When I approve, create `docs/plans/day-NN.md`. Nothing starts before that.
   Keep it short: done-when, key decisions, task table, and any commands I need for my tasks.
7. After approval, change an Owner only by editing the plan file.

**Plan files are local tracking only.** `docs/plans/` is git-ignored: never commit a plan.
Delete the day's plan file at day end, after the day's PR is merged.

### 2. Execution (strictly one task at a time, in plan order)
- Never work ahead. Never start task N+1 before task N is marked ✔ reviewed.
- `agent` task: do it, compile/run it, mark it 🔄, explain it briefly, and say
  "Your turn: task N" if the next task is `developer`.
- `developer` task: WAIT. Do not touch my code or start the next task.
  If I ask a question, give a hint, not a solution, unless I say "show me".
- When I say "done": review my code like a strict reviewer. Compile it, run it, test it, read it.
  Report issues. I fix them. Only when the review passes, mark ✔ and move on.
- If an `agent` task turns out to need a design decision, STOP and ask me.
- If I am stuck on a `developer` task and ask for help,
  give a hint first. Only if I ask to hand it over, change the Owner in the plan.
- Status symbols: ☐ todo · 🔄 done, awaiting review · ✔ reviewed


### 3. Day end
1. Check each "Done when" criterion from the course against the code. Report pass/fail.
   If a day has only a "Break it" and no "Done when", the Break it outcome is the pass criterion.
2. If anything is red, say so. Do not close the day.
3. If all are green, tick the plan, update "Current day" in this file, and propose a commit message.
4. After I approve: commit on the day's branch, push it, and open a PR into `master`.
5. When I approve the PR, merge it, then tag the merge commit on `master` as `day-NN`.
6. Delete `docs/plans/day-NN.md` (it was never committed).

## Git flow
- `master` is the main branch. Never commit to it directly. Never force-push.
- Each course day gets its own branch, `day/NN`, created from an up-to-date `master` at the start of planning.
  Everything for that day (code, docs) is committed on it. Plan files are never committed.
- At day end, after my approval: push, open a PR into `master`, merge only when I approve, then tag `day-NN` on `master`.
- Work outside any course day (extra sessions): create a new branch from `master` before changing anything,
  named `extra/<short-topic>`. Do only what I instruct. PR and merge only when I ask.
- Commit messages: short, imperative, one logical change per commit.

## Observability thread (from Day 5)
Every build ends with one look at the trace/metrics:
"what did this request actually do, and what did it cost?"
