## Agent skills

### Issue tracker

Issues and specs live as markdown files under `.scratch/<feature>/`. The GitHub remote (`origin`) isn't used for tracking: work is committed straight to `main`, so neither GitHub issues nor PRs are a triage surface. See `docs/agents/issue-tracker.md`.

### Triage labels

Default five canonical roles (`needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`). See `docs/agents/triage-labels.md`.

### Domain docs

Single-context — `CONTEXT.md` + `docs/adr/` at the repo root. See `docs/agents/domain.md`.

### Running tests

Surefire runs both `*Tests` and `*IT` classes; there is no Failsafe, so `-Dit.test=` selects nothing. Run one class with `mvn test -Dtest=GlobalExceptionHandlerIT`. Most `*IT` classes start the demo app in `src/test/java/com/example/demo` with a PostgreSQL Testcontainer, so Docker must be running.
