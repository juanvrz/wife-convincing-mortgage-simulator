# The model

The simulation runs month by month. The code is in `backend/src/main/java/com/juanvrz/mortgagesim/service`.

## Day one

Both plans buy the same house and pay the same purchase costs.

```
loan            = house price × (1 − down payment rate)     (zero when paying in cash)
money left over = savings − house price × (1 + purchase costs rate) + loan
```

The money left over fills the cash buffer first. The rest is invested.

## Every month

1. Investments grow by `(1 + annual return)^(1/12) − 1`.
2. The instalment is paid, if there is still a mortgage.
3. If the budget covers the instalment, what remains tops up the buffer and is then invested.
4. If it does not, the shortfall comes from the buffer, and then from selling investments.

When the mortgage ends the instalment is zero, so the whole budget is invested.

The instalment uses French amortisation, with `i` = nominal annual rate / 12 and `n` = number of months:

```
instalment = loan × i / (1 − (1 + i)^−n)
```

## Tax

Investment gains pay Spanish savings tax (IRPF, 2026 scale) when sold:

| Gain in the year | Rate |
|---|---|
| Up to €6,000 | 19% |
| €6,000 to €50,000 | 21% |
| €50,000 to €200,000 | 23% |
| €200,000 to €300,000 | 27% |
| Above €300,000 | 30% |

Each sale is part gain and part original money, in the same proportion as the whole portfolio.

## Net worth

```
net worth = house value − debt + cash + investments − tax due if all investments were sold now
```

Assuming one single sale pushes gains into the higher brackets, so the tax is on the high side for both plans.

## Break-even return and scenarios

The break-even return is the annual return at which both plans tie, searched between −10% and 30%. If the money runs out at some return, the mortgage plan counts as losing there.

Four scenarios change only the investment return: 3 points lower, as entered, 3 points higher, and a 35% fall in year one followed by the entered return. The 3 points and the 35% are illustrative choices, not forecasts.

## Default values

| Input | Default | Origin |
|---|---|---|
| Mortgage rate | 3.07% | Average initial rate of new fixed-rate home mortgages in Spain, October 2026, provisional ([INE](https://www.ine.es/dyngs/Prensa/H1026.pdf)) |
| Purchase costs | 10% | Rough figure for tax, notary and registry. It varies by region |
| Investment return | 5% | Assumption, after fund fees |
| House price growth and inflation | 2% | Assumption |
| House price, savings, budget, buffer | | Made-up example |

## What it leaves out

- **Volatility.** Returns are constant, apart from the crash scenario. Real markets are bumpier, and that hurts most when investments must be sold to pay instalments.
- **Variable rates, early repayment and refinancing.**
- **Mortgage extras:** valuation, arrangement fees and linked insurance. They would favour paying in cash.
- **Tax on selling the house, wealth tax and mortgage tax relief.**
- **Offsetting investment losses** against gains.
- **Owning costs** such as property tax, community fees and repairs. They are the same in both plans.
- **A budget that grows** with salary or inflation.

House price growth never changes the winner, because both plans own the same house. A test checks this.

Calculations use `double` and are rounded to cents in the response.
