const SIMULATION_YEARS = 30;
const CASH = 'CASH_PURCHASE';
const TERMS = { SHORT: 'Corto plazo', MEDIUM: 'Medio plazo', LONG: 'Largo plazo' };
const MEASURES = {
  netWorth: 'Casa más inversiones y efectivo, menos la deuda y los impuestos de vender la inversión.',
  available: 'Efectivo más inversiones, descontados los impuestos de vender. No incluye la casa ni resta la deuda.',
};

const form = document.getElementById('form');
const results = document.getElementById('results');
const errorBox = document.getElementById('error');
const fields = [...form.querySelectorAll('input')];

let simulation;
let measure = 'netWorth';

const euros = value => new Intl.NumberFormat('es-ES',
  { style: 'currency', currency: 'EUR', maximumFractionDigits: 0, useGrouping: 'always' }).format(value);
const number = value => new Intl.NumberFormat('es-ES', { useGrouping: 'always' }).format(value);
const percent = value => new Intl.NumberFormat('es-ES',
  { style: 'percent', maximumFractionDigits: 1 }).format(value);

/** Creates an element. Text always goes through textContent, never innerHTML. */
function el(tag, { text, className } = {}, ...children) {
  const node = document.createElement(tag);
  if (text !== undefined) node.textContent = text;
  if (className) node.className = className;
  node.append(...children);
  return node;
}

function svg(tag, attributes, text) {
  const node = document.createElementNS('http://www.w3.org/2000/svg', tag);
  for (const [name, value] of Object.entries(attributes)) node.setAttribute(name, value);
  if (text !== undefined) node.textContent = text;
  return node;
}

/* ---------- Form ---------- */

function readForm() {
  const request = { simulationYears: SIMULATION_YEARS };
  for (const field of fields) {
    const value = field.valueAsNumber;
    // Round so that 3.07% is sent as 0.0307 and not 0.030699999999999998.
    request[field.name] = 'percent' in field.dataset ? Number((value / 100).toFixed(8)) : value;
  }
  return request;
}

function firstInvalidField() {
  fields.forEach(field => field.setAttribute('aria-invalid', String(!field.checkValidity())));
  return fields.find(field => !field.checkValidity());
}

function labelOf(field) {
  return field.closest('label').firstChild.textContent;
}

function showError(message) {
  errorBox.textContent = message;
  errorBox.hidden = false;
  results.hidden = true;
}

function explainProblem(problem) {
  if (problem.code === 'CANNOT_BUY_IN_CASH') {
    const { housePrice, purchaseCostsRate } = readForm();
    return `Con esos ahorros no se puede pagar la casa al contado: hacen falta ${euros(housePrice * (1 + purchaseCostsRate))} con los gastos incluidos.`;
  }
  if (problem.code === 'CANNOT_PAY_INSTALMENTS') {
    return 'Con estos datos el dinero se acaba antes de terminar de pagar la hipoteca. Prueba con más dinero al mes, más entrada o más plazo.';
  }
  return 'No se ha podido calcular. Revisa los datos e inténtalo de nuevo.';
}

async function calculate() {
  const invalid = firstInvalidField();
  if (invalid) {
    showError(`Revisa «${labelOf(invalid)}»: debe estar entre ${number(invalid.min)} y ${number(invalid.max)}${invalid.step === '1' ? ', sin decimales' : ''}.`);
    invalid.focus();
    return;
  }
  results.classList.add('loading');
  try {
    const response = await fetch('api/simulations', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(readForm()),
    });
    const body = await response.json();
    if (!response.ok) {
      showError(explainProblem(body));
      return;
    }
    simulation = body;
    errorBox.hidden = true;
    results.hidden = false;
    render();
  } catch {
    showError('No hay conexión con el simulador. Comprueba que sigue en marcha.');
  } finally {
    results.classList.remove('loading');
  }
}

/* ---------- Results ---------- */

const leaderName = difference => difference > 0 ? 'Hipoteca e invertir' : 'Al contado';
const isTie = difference => Math.abs(difference) < 1;

function render() {
  renderVerdict();
  renderHorizons();
  renderScenarios();
  renderYearly();
  renderChart();
}

function renderVerdict() {
  const last = simulation.horizons.at(-1);
  const base = Number(last.difference);
  const title = isTie(base)
    ? `A ${last.years} años, los dos planes empatan`
    : `A ${last.years} años gana ${base > 0 ? 'hipotecarse e invertir' : 'pagar al contado'}, por ${euros(Math.abs(base))}`;
  document.getElementById('verdict').textContent = title;

  const flips = simulation.scenarios.some(s =>
    !s.affordable || Math.sign(s.differences.at(-1).amount) !== Math.sign(base));
  const today = isTie(base) ? '' : `Son ${euros(Math.abs(last.differenceToday))} de hoy, descontada la inflación. `;
  document.getElementById('verdict-detail').textContent = today + (flips
    ? 'Pero no es seguro: en alguno de los escenarios de abajo el resultado cambia.'
    : 'El resultado se mantiene en todos los escenarios de abajo.');

  const breakEven = last.breakEvenReturn;
  document.getElementById('break-even').textContent =
    `La cuota sería de ${euros(simulation.monthlyPayment)} al mes. ` + (breakEven === null
      ? 'No hay ninguna rentabilidad razonable en la que los dos planes empaten.'
      : `Hipotecarse compensa a ${last.years} años si la inversión rinde más de un ${percent(breakEven)} al año.`);
}

function renderHorizons() {
  const cards = simulation.horizons.map(h => {
    const difference = Number(h.difference);
    const list = el('dl', {},
      el('dt', { text: 'Al contado' }), el('dd', { text: euros(h.cashNetWorth) }),
      el('dt', { text: 'Hipoteca e invertir' }), el('dd', { text: euros(h.mortgageNetWorth) }),
      el('dt', { text: 'Rentabilidad para empatar' }),
      el('dd', { text: h.breakEvenReturn === null ? 'No hay' : percent(h.breakEvenReturn) }));
    return el('article', { className: 'horizon' },
      el('h3', { text: `${TERMS[h.term]}: ${h.years} años` }),
      el('p', { className: 'amount', text: isTie(difference) ? 'Empate' : `+${euros(Math.abs(difference))}` }),
      el('p', { text: isTie(difference) ? 'Da igual un plan que otro' : `a favor de «${leaderName(difference)}»` }),
      list);
  });
  document.getElementById('horizons').replaceChildren(...cards);
}

function scenarioName({ scenario, investmentReturn }) {
  const rate = percent(investmentReturn);
  return {
    PESSIMISTIC: `Pesimista: ${rate} al año`,
    BASE: `Lo previsto: ${rate} al año`,
    OPTIMISTIC: `Optimista: ${rate} al año`,
    EARLY_CRASH: `La bolsa cae un 35 % el primer año y luego ${rate}`,
  }[scenario];
}

function headerRow(titles) {
  return el('thead', {}, el('tr', {}, ...titles.map(text => {
    const cell = el('th', { text });
    cell.scope = 'col';
    return cell;
  })));
}

function rowHeader(text) {
  const cell = el('th', { text });
  cell.scope = 'row';
  return cell;
}

function renderScenarios() {
  const years = simulation.horizons.map(h => h.years);
  const rows = simulation.scenarios.map(s => {
    const cells = s.affordable
      ? s.differences.map(({ amount }) => isTie(amount)
        ? el('td', { text: 'Empate' })
        : el('td', { text: `+${euros(Math.abs(amount))}` }, el('small', { text: leaderName(amount) })))
      : [Object.assign(el('td', { text: 'No llega el dinero para pagar la hipoteca' }), { colSpan: years.length })];
    return el('tr', {}, rowHeader(scenarioName(s)), ...cells);
  });
  document.getElementById('scenarios').replaceChildren(
    headerRow(['Escenario', ...years.map(y => `${y} años`)]), el('tbody', {}, ...rows));
}

const snapshots = planId => simulation.plans.find(p => p.planId === planId).yearlySnapshots;
const available = s => s.cash + s.investments - s.latentTax;
const valueOf = s => measure === 'netWorth' ? s.netWorth : available(s);

function series() {
  return [
    { className: 'cash', name: 'Al contado', values: snapshots(CASH).map(valueOf) },
    { className: 'mortgage', name: 'Hipoteca e invertir', values: snapshots('MORTGAGE_AND_INVEST').map(valueOf) },
  ];
}

function renderYearly() {
  const mortgage = snapshots('MORTGAGE_AND_INVEST');
  const rows = snapshots(CASH).map((cash, year) => el('tr', {},
    rowHeader(String(year)),
    ...[cash.netWorth, mortgage[year].netWorth, available(cash), available(mortgage[year]), mortgage[year].mortgageDebt]
      .map(value => el('td', { text: euros(value) }))));
  document.getElementById('yearly').replaceChildren(
    headerRow(['Año', 'Patrimonio, contado', 'Patrimonio, hipoteca', 'Disponible, contado', 'Disponible, hipoteca', 'Deuda pendiente']),
    el('tbody', {}, ...rows));
}

/* ---------- Chart ---------- */

function niceStep(range) {
  const raw = range / 4;
  const power = 10 ** Math.floor(Math.log10(raw));
  return [1, 2, 2.5, 5, 10].map(m => m * power).find(step => step >= raw);
}

const compact = value => new Intl.NumberFormat('es-ES', { notation: 'compact', maximumFractionDigits: 1 }).format(value);

function renderChart() {
  document.getElementById('measure-help').textContent = MEASURES[measure];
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
    'aria-label': `Evolución en ${lastYear} años. Usa las flechas para recorrer los años; los datos están también en la tabla.` });

  for (let tick = bottom; tick <= top + step / 2; tick += step) {
    root.append(
      svg('line', { x1: margin.left, x2: width - margin.right, y1: y(tick), y2: y(tick), class: Math.abs(tick) < step / 2 ? 'base' : 'grid' }),
      svg('text', { x: margin.left - 8, y: y(tick) + 4, 'text-anchor': 'end' }, `${compact(tick)} €`));
  }
  const yearStep = width < 520 ? 10 : 5;
  for (let year = 0; year <= lastYear; year += yearStep) {
    root.append(svg('text', { x: x(year), y: height - 6, 'text-anchor': year === lastYear ? 'end' : 'middle' },
      year === 0 ? 'Hoy' : `Año ${year}`));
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
    tooltip.replaceChildren(el('div', { text: current === 0 ? 'Hoy, recién comprada' : `Año ${current}` }),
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
  const params = new URLSearchParams(fields.map(field => [field.name, field.value]));
  return `${location.origin}${location.pathname}?${params}`;
}

form.addEventListener('submit', event => {
  event.preventDefault();
  calculate();
});

document.getElementById('share').addEventListener('click', async () => {
  const status = document.getElementById('share-status');
  try {
    await navigator.clipboard.writeText(shareUrl());
    status.textContent = 'Enlace copiado';
  } catch {
    history.replaceState(null, '', shareUrl());
    status.textContent = 'Copia el enlace de la barra de direcciones';
  }
});

document.querySelectorAll('[data-measure]').forEach(button => button.addEventListener('click', () => {
  measure = button.dataset.measure;
  document.querySelectorAll('[data-measure]').forEach(b => b.setAttribute('aria-pressed', String(b === button)));
  renderChart();
}));

let lastWidth = 0;
new ResizeObserver(([entry]) => {
  const width = Math.round(entry.contentRect.width);
  if (simulation && width && width !== lastWidth) {
    lastWidth = width;
    renderChart();
  }
}).observe(document.getElementById('chart'));

loadFromUrl();
calculate();
