# Wife-Convincing Mortgage Simulator

**English** | [Español](README.es.md)

You have enough savings to buy a house outright. Should you?

This tool compares two ways of spending the same money:

- **Pay in cash:** buy the house today and invest whatever is left.
- **Mortgage and invest:** make a down payment, set aside a reserve for the instalments, and invest the rest in one go.

Two houses, one per plan, change as you move through 30 years: how much of each is paid for, and how much money piles up next to it. The simulator shows which plan leaves you wealthier after 5, 15 and 30 years, and how easily that answer changes. When paying in cash wins, it says so.

![The simulator in Spanish at year 12: a blue house paid in cash and an orange one partly owed to the bank, each next to its stacks of coins](docs/screenshot.png)

## Run it

You need [JDK 21 or later](https://adoptium.net/). Maven downloads itself. First, get the project:

```bash
git clone https://github.com/juanvrz/wife-convincing-mortgage-simulator.git
cd wife-convincing-mortgage-simulator
```

### Windows, with a double click

`JAVA_HOME` must point to the JDK. Build the program once:

1. Double-click `desktop/Crear ejecutable.cmd`.
2. Open `dist/simulator/simulator.exe`.

The browser opens by itself. A small window stays open while the simulator runs, and closing it switches everything off.

The program includes its own Java, so you can copy the whole `simulator` folder to another Windows PC. The `.exe` does not work without the files next to it. Windows may show a warning there, because the program is not signed.

### From the command line

```bash
cd backend
./mvnw spring-boot:run      # Windows: .\mvnw.cmd spring-boot:run
```

Open <http://localhost:8080>. Press `Ctrl + C` in the terminal to stop it.

The page is in Spanish and English: it follows the browser's language, and two buttons switch it.

## What the default example shows

A €250,000 house, €300,000 in savings, 20% down, a €50,000 reserve for instalments and a 30-year mortgage at 3.07%. That leaves €175,000 to invest on day one, after €25,000 in purchase costs. Amounts are the lead of the winning plan after 30 years, in future euros.

| Investments return | Winner after 30 years | Lead |
|---|---|---|
| 2% a year | Cash | €71,152 |
| 5% a year | Mortgage and invest | €76,512 |
| 8% a year | Mortgage and invest | €455,635 |
| −35% in year one, then 5% a year | Cash | €107,398 |

The mortgage plan needs about 3.8% a year to break even. That is more than the 3.07% loan rate because investment gains are taxed and the reserve earns nothing.

## How the comparison stays fair

- Both plans start with the same savings, and no money is added later.
- Both run through the same code. Only the loan and the reserve to pay it change.
- If the savings run out before the mortgage does, the instalments paid from your salary are charged to the mortgage plan.
- Net worth is counted after the tax due on selling the investments.

[docs/MODEL.md](docs/MODEL.md) has the formulas, the assumptions and what the model leaves out.

## API

`POST /api/simulations`, with rates as fractions:

```bash
curl http://localhost:8080/api/simulations -H "Content-Type: application/json" -d '{
  "housePrice": 250000, "purchaseCostsRate": 0.10, "initialSavings": 300000,
  "downPaymentRate": 0.20, "mortgageRate": 0.0307,
  "mortgageYears": 30, "investmentReturn": 0.05, "propertyAppreciation": 0.02,
  "inflation": 0.02, "instalmentReserve": 50000, "simulationYears": 30 }'
```

Errors are problem details with a `code`: `INVALID_INPUT` (400) or `CANNOT_BUY_IN_CASH` (422). `GET /api/health` returns `ok`.

## Where things are

```
backend/   Java engine, REST API and tests
  src/main/resources/static/   the web page (HTML, CSS and JavaScript)
desktop/   script and icon for the Windows program
docs/      the model, and how this was built
```

There is no separate `frontend/` project. The page is a few plain files with nothing to compile, and Spring Boot serves whatever is in `static/`, so one program runs everything.

## Tests

```bash
cd backend
./mvnw clean test
```

GitHub Actions runs them on every push and builds the Windows program.

## Built with Claude Code

Java 21, Spring Boot and plain HTML, CSS and JavaScript. [docs/BUILT_WITH_CLAUDE.md](docs/BUILT_WITH_CLAUDE.md) explains who decided what and how the result was checked.

This is a thinking aid, not financial advice.
