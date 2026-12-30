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
- `backend/src/main/resources/static`: the web page, plain JavaScript with no build step. `app.js` has the form and results, `scene.js` the two houses, `i18n.js` the texts.
- `.../desktop`: launcher used only by the packaged `.exe`, switched on by `-Dmortgagesim.desktop=true`.
- `docs/MODEL.md`: formulas, assumptions and limits.

## Rules

- Both plans must go through `PlanSimulator.run` and differ only in the loan and its reserve for instalments. The savings are the only money: do not add monthly contributions. Never add logic that favours one plan.
- The page must show unfavourable scenarios as clearly as favourable ones.
- When the model changes, update `docs/MODEL.md`, and the example in both READMEs if its figures move.
- Test the engine with figures that can be worked out by hand.
- Blue always means the cash plan and orange the mortgage plan. Everything drawn in the scene stands for a real figure.
- Rates are fractions in the API (0.03) and percentages in the page (3).
- Code, commits and docs in English. `README.es.md` is the Spanish copy of `README.md`: change both together. Page texts live in `static/i18n.js`: add every text in Spanish and English.
- Do not add dependencies without asking.
- In the page, insert text with `textContent`, never `innerHTML`.
