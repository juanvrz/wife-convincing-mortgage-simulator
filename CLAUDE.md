# CLAUDE.md

Compares paying for a house in cash with making a down payment and investing the rest.

## Commands

Run from `backend/` (on Windows PowerShell, use `.\mvnw.cmd`):

- Tests: `./mvnw clean test`
- One test class: `./mvnw test -Dtest=SimulationServiceTest`
- Run: `./mvnw spring-boot:run`, then open http://localhost:8080
- Windows program: `../desktop/build.ps1`, which writes to `dist/` (not committed)

## Layout

- `backend/src/main/java/com/juanvrz/mortgagesim/service`: the engine. `PlanSimulator` runs one plan; `SimulationService` compares them.
- `.../controller`: REST API and error handling. `.../model`: request and response records.
- `backend/src/main/resources/static`: the web page, plain JavaScript with no build step.
- `.../desktop`: launcher used only by the packaged `.exe`, switched on by `-Dmortgagesim.desktop=true`.
- `docs/MODEL.md`: formulas, assumptions and limits.

## Rules

- Both plans must go through `PlanSimulator.run` and differ only in the loan. Never add logic that favours one plan.
- The page must show unfavourable scenarios as clearly as favourable ones.
- When the model changes, update `docs/MODEL.md`, and the README example if its figures move.
- Test the engine with figures that can be worked out by hand.
- Rates are fractions in the API (0.03) and percentages in the page (3).
- Code, commits and docs in English; the page in Spanish.
- Do not add dependencies without asking.
- In the page, insert text with `textContent`, never `innerHTML`.
