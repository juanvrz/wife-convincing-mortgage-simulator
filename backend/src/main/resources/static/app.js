import { language, setLanguage, t, translatePage } from './i18n.js';
import { drawScene } from './scene.js';
import { el, svg } from './dom.js';

const SIMULATION_YEARS = 30;
const CASH = 'CASH_PURCHASE';
const MORTGAGE = 'MORTGAGE_AND_INVEST';
const PLAY_MILLISECONDS = 2400;

const $ = id => document.getElementById(id);
const form = $('form');
const fields = [...form.querySelectorAll('input[name]')];
const returnField = form.elements.investmentReturn;
const results = [...document.querySelectorAll('.result')];
const reducedMotion = matchMedia('(prefers-reduced-motion: reduce)');

let simulation;
let request; // The inputs that produced the simulation on screen.
let year = SIMULATION_YEARS;
let horizon = 2; // Index of the 5, 15 or 30 year comparison in use.
let measure = 'netWorth';

const format = (value, options) => new Intl.NumberFormat(t('locale'), options).format(value);
const number = value => format(value, { useGrouping: 'always' });
const euros = value => format(value, { style: 'currency', currency: 'EUR', maximumFractionDigits: 0, useGrouping: 'always' });
const percent = value => format(value, { style: 'percent', maximumFractionDigits: 1 });
const compactEuros = value => format(value, { style: 'currency', currency: 'EUR', notation: 'compact', maximumFractionDigits: 1 });

/* ---------- Form ---------- */

function readForm() {
  const values = { simulationYears: SIMULATION_YEARS };
  for (const field of fields) {
    const value = field.valueAsNumber;
    // Round so that 3.07% is sent as 0.0307 and not 0.030699999999999998.
    values[field.name] = 'percent' in field.dataset ? Number((value / 100).toFixed(8)) : value;
  }
  return values;
}

function firstInvalidField() {
  fields.forEach(field => field.setAttribute('aria-invalid', String(!field.checkValidity())));
  return fields.find(field => !field.checkValidity());
}

/** Keeps the last good result on screen, faded, so the page does not jump while typing. */
function showError(message) {
  $('error').textContent = message;
  $('error').hidden = false;
  results.forEach(node => node.classList.add('stale'));
}

function explainProblem(problem) {
  if (problem.code === 'CANNOT_BUY_IN_CASH') {
    const { housePrice, purchaseCostsRate } = readForm();
    return t('errorCash', euros(housePrice * (1 + purchaseCostsRate)));
  }
  return t('errorUnknown');
}

let latestCall = 0;

async function calculate() {
  const call = ++latestCall;
  const invalid = firstInvalidField();
  if (invalid) {
    showError(t('errorRange', t(invalid.name), number(invalid.min), number(invalid.max), invalid.step === '1'));
    return;
  }
  const values = readForm();
  try {
    const response = await fetch('api/simulations', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(values),
    });
    const body = await response.json();
    if (call !== latestCall) return; // A newer calculation is on its way.
    if (!response.ok) {
      showError(explainProblem(body));
      return;
    }
    const first = !simulation;
    simulation = body;
    request = values;
    $('error').hidden = true;
    results.forEach(node => {
      node.hidden = false;
      node.classList.remove('stale');
    });
    render();
    if (first && !reducedMotion.matches) play();
  } catch (error) {
    if (call !== latestCall) return;
    if (!(error instanceof TypeError) && !(error instanceof SyntaxError)) throw error;
    showError(t('errorOffline'));
  }
}

let typing;
function calculateSoon() {
  clearTimeout(typing);
  typing = setTimeout(calculate, 200);
}

/* ---------- Results ---------- */

const snapshots = planId => simulation.plans.find(p => p.planId === planId).yearlySnapshots;
const available = s => s.cash + s.investments - s.latentTax;
const isTie = difference => Math.abs(difference) < 1;
const planName = difference => t(difference > 0 ? 'mortgage' : 'cash');
const lead = difference => isTie(difference) ? t('tie') : `+${euros(Math.abs(difference))}`;

function render() {
  renderYear();
  renderDayOne();
  renderHorizon();
  renderYearly();
  renderChart();
}

/** Everything that depends on the year chosen in the timeline. */
function renderYear() {
  const cash = snapshots(CASH)[year];
  const mortgage = snapshots(MORTGAGE)[year];
  const difference = mortgage.netWorth - cash.netWorth;

  $('verdict').textContent = year === 0 ? t('verdictToday')
    : isTie(difference) ? t('verdictTie', year)
    : t(difference > 0 ? 'verdictMortgage' : 'verdictCash', year, euros(Math.abs(difference)));
  $('year').value = year;
  $('year').setAttribute('aria-valuetext', yearName(year));
  $('year-label').textContent = yearName(year);

  const mostMoney = Math.max(...[CASH, MORTGAGE].flatMap(id => snapshots(id).map(available)));
  const coin = drawScene($('scene'), $('sun'), {
    progress: year / SIMULATION_YEARS,
    mostMoney,
    plans: [cash, mortgage].map((s, i) => ({
      className: ['cash', 'mortgage'][i],
      owned: s.propertyValue > 0 ? Math.max(0, 1 - s.mortgageDebt / s.propertyValue) : 1,
      money: available(s),
      ahead: !isTie(difference) && (difference > 0) === (i === 1),
    })),
  });
  $('scene-key').textContent = t('sceneKey', euros(coin));

  const payment = year < request.mortgageYears ? simulation.monthlyPayment : 0;
  $('plans').replaceChildren(planSummary('cash', cash, 0), planSummary('mortgage', mortgage, payment));
  document.querySelectorAll('#horizons button').forEach((button, i) =>
    button.setAttribute('aria-pressed', String(simulation.horizons[i].years === year)));
}

const yearName = value => value === 0 ? t('today') : t('yearNumber', value);

function planSummary(className, snapshot, payment) {
  const rows = [['available', available(snapshot)], ['debtRow', snapshot.mortgageDebt], ['paymentRow', payment]];
  return el('div', { className: `plan ${className}` },
    el('h3', { text: t(className) }),
    el('p', { className: 'total', text: euros(snapshot.netWorth) }),
    el('dl', {}, ...rows.flatMap(([key, value]) => [el('dt', { text: t(key) }), el('dd', { text: euros(value) })])));
}

/** How each plan splits the same savings before anything grows. */
function renderDayOne() {
  const costs = request.housePrice * request.purchaseCostsRate;
  const split = (className, houseKey, house, start) => {
    const parts = [[houseKey, house, 'house'], ['dayCosts', costs, 'costs'],
      ['dayReserve', start.cash, 'reserve'], ['dayInvested', start.investments, 'invested']]
      .filter(([, amount]) => amount >= 1);
    const bar = el('div', { className: 'split' }, ...parts.map(([, amount, part]) => {
      const piece = el('i', { className: part });
      piece.style.flexGrow = amount;
      return piece;
    }));
    return el('div', { className: `plan ${className}` }, el('h3', { text: t(className) }), bar,
      el('dl', {}, ...parts.flatMap(([key, amount, part]) => [
        el('dt', {}, el('i', { className: part }), t(key)), el('dd', { text: euros(amount) })])));
  };
  const mortgage = snapshots(MORTGAGE)[0];
  $('day-one').replaceChildren(
    split('cash', 'dayHouse', request.housePrice, snapshots(CASH)[0]),
    split('mortgage', 'dayDownPayment', request.housePrice - simulation.loanAmount, mortgage));

  const payment = euros(simulation.monthlyPayment);
  const reserveYears = mortgage.cash / simulation.monthlyPayment / 12;
  const { fundsRunOutYear } = simulation.plans.find(p => p.planId === MORTGAGE);
  $('reserve').textContent = [
    mortgage.cash < 1 ? t('reserveNone', payment)
      : reserveYears >= request.mortgageYears ? t('reserveCoversAll', payment)
      : t('reserveLasts', payment, format(reserveYears, { maximumFractionDigits: 1 })),
    fundsRunOutYear === null ? '' : t('runsOut', fundsRunOutYear),
  ].join(' ').trim();
}

/** Everything that depends on the 5, 15 or 30 year comparison. */
function renderHorizon() {
  $('horizons').replaceChildren(...simulation.horizons.map((h, i) => {
    const button = el('button', {},
      el('span', { text: `${t(h.term)}, ${t('years', h.years)}` }),
      el('strong', { text: lead(h.difference) }),
      el('span', { text: isTie(h.difference) ? '' : planName(h.difference) }));
    button.type = 'button';
    button.setAttribute('aria-pressed', String(h.years === year));
    button.addEventListener('click', () => {
      horizon = i;
      showYear(h.years);
      renderHorizon();
      document.querySelectorAll('#horizons button')[i].focus();
    });
    return button;
  }));
  renderTippingPoint();
  renderScenarios();
}

function renderTippingPoint() {
  const { years, breakEvenReturn, difference, differenceToday } = simulation.horizons[horizon];
  const slider = $('return');
  slider.value = returnField.value;
  $('return-label').textContent = percent(request.investmentReturn);
  slider.setAttribute('aria-valuetext', percent(request.investmentReturn));
  $('break-even').textContent = breakEvenReturn === null ? t('noBreakEven')
    : t('breakEven', years, percent(breakEvenReturn), euros(Math.abs(differenceToday)));

  // Without a tie, the whole track takes the winner's colour.
  const share = breakEvenReturn === null ? (difference > 0 ? 0 : 1)
    : (breakEvenReturn * 100 - slider.min) / (slider.max - slider.min);
  const visible = breakEvenReturn !== null && share >= 0 && share <= 1;
  const clamped = Math.max(0, Math.min(1, share));
  // The centre of the thumb travels from 14px to 100% - 14px.
  slider.parentElement.style.setProperty('--tip', visible ? `calc(14px + ${clamped} * (100% - 28px))` : `${clamped * 100}%`);
  $('tipping-mark').hidden = !visible;
  $('tipping-mark').textContent = visible ? t('tiesAt', percent(breakEvenReturn)) : '';
}

function renderScenarios() {
  const { years, difference } = simulation.horizons[horizon];
  const amounts = simulation.scenarios.map(s => s.differences[horizon].amount);
  const largest = Math.max(1, ...amounts.map(amount => Math.abs(amount)));
  const changes = amounts.some(amount => Math.sign(amount) !== Math.sign(difference));
  $('scenarios-help').textContent = t(changes ? 'changes' : 'holds', years);

  $('scenarios').replaceChildren(...simulation.scenarios.map((s, i) => {
    const amount = amounts[i];
    const bar = el('i', { className: amount > 0 ? 'mortgage' : 'cash' });
    bar.style.width = `${Math.abs(amount) / largest * 50}%`;
    const runsOut = s.fundsRunOutYear !== null && s.fundsRunOutYear <= years;
    return el('li', {},
      el('div', { className: 'caption' },
        el('span', { text: t(s.scenario, percent(s.investmentReturn)) }),
        el('strong', { text: isTie(amount) ? t('tie') : `${lead(amount)} ${planName(amount)}` })),
      el('div', { className: 'lean' }, bar),
      ...(runsOut ? [el('p', { className: 'quiet', text: t('runsOutShort', s.fundsRunOutYear) })] : []));
  }));
}

function renderYearly() {
  const mortgage = snapshots(MORTGAGE);
  const rows = snapshots(CASH).map((cash, i) => {
    const header = el('th', { text: String(i) });
    header.scope = 'row';
    return el('tr', {}, header,
      ...[cash.netWorth, mortgage[i].netWorth, available(cash), available(mortgage[i]), mortgage[i].mortgageDebt]
        .map(value => el('td', { text: euros(value) })));
  });
  const titles = ['year', 'netWorthCash', 'netWorthMortgage', 'availableCash', 'availableMortgage', 'debt'].map(key => {
    const cell = el('th', { text: t(key) });
    cell.scope = 'col';
    return cell;
  });
  $('yearly').replaceChildren(el('thead', {}, el('tr', {}, ...titles)), el('tbody', {}, ...rows));
}

/* ---------- Timeline ---------- */

let playing;

function showYear(next) {
  cancelAnimationFrame(playing);
  year = next;
  renderYear();
}

function play() {
  cancelAnimationFrame(playing);
  if (reducedMotion.matches) {
    showYear(SIMULATION_YEARS);
    return;
  }
  const start = performance.now();
  const frame = now => {
    const next = Math.min(SIMULATION_YEARS, Math.floor(Math.max(0, now - start) / PLAY_MILLISECONDS * SIMULATION_YEARS));
    if (next !== year) {
      year = next;
      renderYear();
    }
    if (next < SIMULATION_YEARS) playing = requestAnimationFrame(frame);
  };
  playing = requestAnimationFrame(frame);
}

function series() {
  const valueOf = s => measure === 'netWorth' ? s.netWorth : available(s);
  return [
    { className: 'cash', name: t('cash'), values: snapshots(CASH).map(valueOf) },
    { className: 'mortgage', name: t('mortgage'), values: snapshots(MORTGAGE).map(valueOf) },
  ];
}

/* ---------- Chart ---------- */

function niceStep(range) {
  const raw = range / 4;
  const power = 10 ** Math.floor(Math.log10(raw));
  return [1, 2, 2.5, 5, 10].map(m => m * power).find(step => step >= raw);
}

function renderChart() {
  document.getElementById('measure-help').textContent = t(`${measure}Help`);
  const container = document.getElementById('chart');
  const lines = series();
  const lastYear = lines[0].values.length - 1;
  const width = container.clientWidth || 600;
  const height = 320;
  const margin = { top: 12, right: 12, bottom: 28, left: 56 };

  const all = lines.flatMap(line => line.values);
  const step = niceStep(Math.max(...all, 1) - Math.min(...all, 0));
  const bottom = Math.floor(Math.min(...all, 0) / step) * step;
  const top = Math.ceil(Math.max(...all, 1) / step) * step;
  const x = year => margin.left + year / lastYear * (width - margin.left - margin.right);
  const y = value => height - margin.bottom - (value - bottom) / (top - bottom) * (height - margin.top - margin.bottom);

  const root = svg('svg', { viewBox: `0 0 ${width} ${height}`, height, role: 'img', tabindex: 0,
    'aria-label': t('chartLabel', lastYear) });

  for (let tick = bottom; tick <= top + step / 2; tick += step) {
    root.append(
      svg('line', { x1: margin.left, x2: width - margin.right, y1: y(tick), y2: y(tick), class: Math.abs(tick) < step / 2 ? 'base' : 'grid' }),
      svg('text', { x: margin.left - 8, y: y(tick) + 4, 'text-anchor': 'end' }, compactEuros(tick)));
  }
  const yearStep = width < 520 ? 10 : 5;
  for (let year = 0; year <= lastYear; year += yearStep) {
    root.append(svg('text', { x: x(year), y: height - 6, 'text-anchor': year === lastYear ? 'end' : 'middle' },
      year === 0 ? t('today') : t('yearNumber', year)));
  }
  for (const line of lines) {
    root.append(
      svg('path', { class: line.className, d: line.values.map((v, i) => `${i ? 'L' : 'M'}${x(i).toFixed(1)},${y(v).toFixed(1)}`).join('') }),
      svg('circle', { class: line.className, r: 5, cx: x(lastYear), cy: y(line.values[lastYear]) }));
  }

  const cursor = svg('line', { class: 'cursor', y1: margin.top, y2: height - margin.bottom, visibility: 'hidden' });
  const dots = lines.map(line => svg('circle', { class: line.className, r: 5, visibility: 'hidden' }));
  root.append(cursor, ...dots);
  const tooltip = el('div', { className: 'tooltip' });
  tooltip.hidden = true;

  let current = lastYear;
  function show(year) {
    current = Math.max(0, Math.min(lastYear, year));
    cursor.setAttribute('x1', x(current));
    cursor.setAttribute('x2', x(current));
    cursor.setAttribute('visibility', 'visible');
    dots.forEach((dot, i) => {
      dot.setAttribute('cx', x(current));
      dot.setAttribute('cy', y(lines[i].values[current]));
      dot.setAttribute('visibility', 'visible');
    });
    tooltip.replaceChildren(el('div', { text: current === 0 ? t('today') : t('yearNumber', current) }),
      ...lines.map(line => el('div', {}, el('i', { className: line.className }),
        el('strong', { text: euros(line.values[current]) }), ` ${line.name}`)));
    tooltip.hidden = false;
    const beside = x(current) + 12;
    const fits = beside + tooltip.offsetWidth <= width;
    tooltip.style.left = `${Math.max(0, fits ? beside : x(current) - 12 - tooltip.offsetWidth)}px`;
  }
  function hide() {
    tooltip.hidden = true;
    [cursor, ...dots].forEach(node => node.setAttribute('visibility', 'hidden'));
  }
  const yearAt = event => Math.round((event.clientX - root.getBoundingClientRect().left - margin.left)
    / (width - margin.left - margin.right) * lastYear);
  root.addEventListener('pointermove', event => show(yearAt(event)));
  root.addEventListener('pointerdown', event => show(yearAt(event)));
  root.addEventListener('pointerleave', hide);
  root.addEventListener('focus', () => show(current));
  root.addEventListener('blur', hide);
  root.addEventListener('keydown', event => {
    const move = { ArrowLeft: -1, ArrowRight: 1 }[event.key];
    if (move) {
      event.preventDefault();
      show(current + move);
    }
  });
  container.replaceChildren(root, tooltip);
}

/* ---------- Wiring ---------- */

function loadFromUrl() {
  const params = new URLSearchParams(location.search);
  fields.forEach(field => {
    if (params.has(field.name)) field.value = params.get(field.name);
  });
}

function shareUrl() {
  const params = new URLSearchParams([...fields.map(field => [field.name, field.value]), ['lang', language]]);
  return `${location.origin}${location.pathname}?${params}`;
}

form.addEventListener('input', calculateSoon);
form.addEventListener('submit', event => {
  event.preventDefault();
  calculate();
});

$('return').addEventListener('input', event => {
  returnField.value = event.target.value;
  $('return-label').textContent = percent(event.target.value / 100);
  calculateSoon();
});
$('year').addEventListener('input', event => showYear(Number(event.target.value)));
$('play').addEventListener('click', play);

$('share').addEventListener('click', async () => {
  try {
    await navigator.clipboard.writeText(shareUrl());
    $('share-status').textContent = t('copied');
  } catch {
    history.replaceState(null, '', shareUrl());
    $('share-status').textContent = t('copyFromBar');
  }
});

document.querySelectorAll('[data-measure]').forEach(button => button.addEventListener('click', () => {
  measure = button.dataset.measure;
  document.querySelectorAll('[data-measure]').forEach(b => b.setAttribute('aria-pressed', String(b === button)));
  renderChart();
}));

document.querySelectorAll('[data-language]').forEach(button => button.addEventListener('click', () => {
  setLanguage(button.dataset.language);
  $('share-status').textContent = '';
  if (simulation) render();
  calculate(); // Also puts any error in the new language.
}));

let lastWidth = 0;
new ResizeObserver(([entry]) => {
  const width = Math.round(entry.contentRect.width);
  if (simulation && width && width !== lastWidth) {
    lastWidth = width;
    renderChart();
  }
}).observe($('chart'));

translatePage();
loadFromUrl();
calculate();
