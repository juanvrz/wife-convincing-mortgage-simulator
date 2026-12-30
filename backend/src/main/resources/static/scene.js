import { svg } from './dom.js';

/*
 * The two houses. Each one shows real figures: the solid part of the wall is the share of the
 * house already paid for, and the coins next to it are the money available.
 */

const GROUND = 230;
const WALL = { x: 30, y: 110, width: 150, height: GROUND - 110 };
const COLUMNS = 5;
const COINS_PER_COLUMN = 16;
const MAX_COINS = COLUMNS * COINS_PER_COLUMN;

let houses;

/** Draws the given year and returns how much money one coin stands for. */
export function drawScene(container, sun, { progress, mostMoney, plans }) {
  houses ??= plans.map(plan => {
    const house = buildHouse(plan.className);
    container.append(house.root);
    return house;
  });
  const coin = coinValue(mostMoney);
  plans.forEach((plan, i) => updateHouse(houses[i], plan, coin));

  // The sun crosses the sky as the years go by.
  sun.style.left = `${8 + 84 * progress}%`;
  sun.style.top = `${70 - 48 * Math.sin(Math.PI * progress)}%`;
  return coin;
}

/** Smallest round amount (1, 2 or 5 times a power of ten) that fits the most money in the stacks. */
function coinValue(mostMoney) {
  const least = Math.max(1, mostMoney / MAX_COINS);
  const power = 10 ** Math.floor(Math.log10(least));
  return [1, 2, 5, 10].map(factor => factor * power).find(value => value >= least);
}

function buildHouse(className) {
  const root = svg('svg', { viewBox: `0 0 400 ${GROUND}`, class: className });
  const hatch = svg('pattern', { id: `hatch-${className}`, width: 12, height: 12, patternUnits: 'userSpaceOnUse', patternTransform: 'rotate(45)' });
  hatch.append(svg('rect', { width: 12, height: 12, class: 'unpaid' }), svg('line', { x1: 0, x2: 0, y1: 0, y2: 12, class: 'hatch' }));
  const paid = svg('rect', { ...WALL, class: 'paid' });
  root.append(
    hatch,
    svg('path', { d: 'M105 60V10L142 21L105 32', class: 'flag' }),
    svg('rect', { x: 142, y: 48, width: 18, height: 44, class: 'chimney' }),
    svg('rect', { ...WALL, fill: `url(#hatch-${className})` }),
    paid,
    svg('rect', { ...WALL, class: 'outline' }),
    svg('path', { d: 'M12 114L105 44L198 114Z', class: 'roof' }),
    svg('path', { d: `M88 ${GROUND}V188a17 17 0 0 1 34 0V${GROUND}Z`, class: 'door' }),
    ...[46, 134].flatMap(x => [
      svg('rect', { x, y: 134, width: 30, height: 32, class: 'glass' }),
      svg('path', { d: `M${x + 15} 134v32`, class: 'glass' }),
    ]));

  const coins = Array.from({ length: MAX_COINS }, (_, i) => svg('rect', {
    x: 212 + Math.floor(i / COINS_PER_COLUMN) * 37,
    y: GROUND - 10 - (i % COINS_PER_COLUMN) * 11,
    width: 32, height: 9, rx: 4, class: 'coin',
  }));
  root.append(...coins);
  return { root, paid, coins };
}

function updateHouse({ root, paid, coins }, { owned, money, ahead }, coin) {
  const height = WALL.height * Math.min(1, owned);
  paid.setAttribute('height', height);
  paid.setAttribute('y', GROUND - height);
  root.classList.toggle('ahead', ahead);
  const count = Math.round(money / coin);
  coins.forEach((node, i) => node.classList.toggle('on', i < count));
}
