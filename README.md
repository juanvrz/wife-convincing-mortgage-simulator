# Wife-Convincing Mortgage Simulator

You have enough savings to buy a house outright. Should you?

This tool compares two ways of spending the same money:

- **Pay in cash:** buy the house today, then invest your monthly budget.
- **Mortgage and invest:** make a down payment, invest the rest, keep a cash buffer, and pay the instalments from your monthly budget.

It shows which plan leaves you wealthier after 5, 15 and 30 years, and how easily that answer changes. When paying in cash wins, it says so.

![The simulator's Spanish interface: inputs, verdict and the comparison at 5, 15 and 30 years](docs/screenshot.png)

## Run it

### Windows, with a double click

Build the program once. You need JDK 21 or later with `JAVA_HOME` set.

1. Double-click `desktop/Crear ejecutable.cmd`.
2. Open `dist/Simulador de hipoteca/Simulador de hipoteca.exe`.

The browser opens by itself. A small window stays open while the simulator runs, and closing it switches everything off.

The program includes its own Java, so you can copy the whole `Simulador de hipoteca` folder to another Windows PC. The `.exe` does not work without the files next to it. Windows may show a warning there, because the program is not signed.

### From the command line

You need JDK 21 or later. Maven downloads itself.

```bash
cd backend
./mvnw spring-boot:run      # Windows: .\mvnw.cmd spring-boot:run
```

Open <http://localhost:8080>. The interface is in Spanish.

## What the default example shows

A €250,000 house, €300,000 in savings, €1,200 a month, 20% down and a 30-year mortgage at 3.07%. Amounts are the lead of the winning plan after 30 years, in future euros.

| Investments return | Winner after 30 years | Lead |
|---|---|---|
| 2% a year | Cash | €68,132 |
| 5% a year | Mortgage and invest | €87,596 |
| 8% a year | Mortgage and invest | €538,034 |
| −35% in year one, then 5% a year | Cash | €137,155 |

The mortgage plan needs about 3.8% a year to break even. That is more than the 3.07% loan rate because investment gains are taxed.

## How the comparison stays fair

- Both plans start with the same savings and get the same money every month.
- Both run through the same code. The only difference is the size of the loan.
- Once the mortgage is repaid, the freed instalment is invested too.
- Net worth is counted after the tax due on selling the investments.

[docs/MODEL.md](docs/MODEL.md) has the formulas, the assumptions and what the model leaves out.

## API

`POST /api/simulations`, with rates as fractions:

```bash
curl http://localhost:8080/api/simulations -H "Content-Type: application/json" -d '{
  "housePrice": 250000, "purchaseCostsRate": 0.10, "initialSavings": 300000,
  "monthlyBudget": 1200, "downPaymentRate": 0.20, "mortgageRate": 0.0307,
  "mortgageYears": 30, "investmentReturn": 0.05, "propertyAppreciation": 0.02,
  "inflation": 0.02, "cashBuffer": 10000, "simulationYears": 30 }'
```

Errors are problem details with a `code`: `INVALID_INPUT` (400), or `CANNOT_BUY_IN_CASH` and `CANNOT_PAY_INSTALMENTS` (422). `GET /api/health` returns `ok`.

## Where things are

```
backend/   Java engine, REST API and tests
  src/main/resources/static/   the web page (HTML, CSS and JavaScript)
desktop/   script and icon for the Windows program
docs/      the model, and how this was built
```

There is no separate `frontend/` project. The page is three plain files with nothing to compile, and Spring Boot serves whatever is in `static/`, so one program runs everything.

## Tests

```bash
cd backend
./mvnw clean test
```

GitHub Actions runs them on every push and builds the Windows program.

## Built with Claude Code

Java 21, Spring Boot and plain HTML, CSS and JavaScript. [docs/BUILT_WITH_CLAUDE.md](docs/BUILT_WITH_CLAUDE.md) explains who decided what and how the result was checked.

This is a thinking aid, not financial advice.
