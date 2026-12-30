/** Every text on the page, in each language. Both dictionaries must have the same keys. */
const TEXTS = {
  es: {
    locale: 'es-ES',
    instalmentReserve: 'Reserva para las cuotas',
    dayOneTitle: 'A dónde van vuestros ahorros el primer día',
    dayOneHelp: 'Lo que no se va en la compra ni en la reserva se invierte de golpe. No se añade más dinero después.',
    dayHouse: 'La casa',
    dayDownPayment: 'Entrada',
    dayCosts: 'Gastos e impuestos',
    dayReserve: 'Reserva para las cuotas',
    dayInvested: 'Inversión de golpe',
    reserveNone: payment => `La cuota es de ${payment} al mes. Sin reserva, cada mes se vende un poco de inversión para pagarla.`,
    reserveLasts: (payment, years) => `La cuota es de ${payment} al mes. La reserva la paga durante ${years} años. Después, cada mes se vende un poco de inversión para pagarla.`,
    reserveCoversAll: payment => `La cuota es de ${payment} al mes. La reserva alcanza para pagar toda la hipoteca sin tocar la inversión.`,
    runsOut: year => `Con estos datos, los ahorros se acaban en el año ${year}. Desde entonces la cuota saldría de vuestro sueldo, y ese dinero se le resta al plan con hipoteca.`,
    runsOutShort: year => `Los ahorros se acaban en el año ${year}`,
    intro: 'Tenéis dinero para pagar la casa entera. ¿La pagáis hoy, o dais una entrada, guardáis algo para las cuotas e invertís el resto? Cambia los números y mira qué pasa.',
    housePrice: 'Precio',
    purchaseCostsRate: 'Gastos e impuestos',
    initialSavings: 'Ahorros hoy',
    downPaymentRate: 'Entrada',
    mortgageRate: 'Interés fijo (TIN)',
    mortgageYears: 'Plazo',
    yearsUnit: 'años',
    investmentReturn: 'Lo que rinde la inversión',
    propertyAppreciation: 'Lo que sube la vivienda',
    inflation: 'Inflación',
    years: count => `${count} años`,
    verdictToday: 'Hoy los dos planes empatan',
    verdictTie: years => `En ${years} años, empate`,
    verdictCash: (years, amount) => `En ${years === 1 ? '1 año' : `${years} años`}, pagar al contado gana por ${amount}`,
    verdictMortgage: (years, amount) => `En ${years === 1 ? '1 año' : `${years} años`}, la hipoteca gana por ${amount}`,
    play: 'Ver pasar los años',
    yearSlider: 'Año que se muestra',
    horizonsLabel: 'Corto, medio y largo plazo',
    debtRow: 'Deuda con el banco',
    paymentRow: 'Cuota al mes',
    sceneKey: coin => `Cada moneda son ${coin} de dinero disponible. La parte rayada de la casa todavía se debe al banco. La bandera marca quién va ganando.`,
    returnTitle: '¿Cuánto tiene que rendir la inversión?',
    breakEven: (years, rate, amount) => `A ${years} años, la hipoteca compensa si la inversión rinde más de un ${rate} al año. Mueve el círculo para probar. Ahora la diferencia es de ${amount} en dinero de hoy.`,
    noBreakEven: 'No hay ninguna rentabilidad razonable en la que los dos planes empaten.',
    tiesAt: rate => `Empate: ${rate}`,
    cashWins: 'Gana el contado',
    mortgageWins: 'Gana la hipoteca',
    changes: years => `Ventaja a ${years} años. Ojo: el ganador cambia según cómo se porte la bolsa.`,
    holds: years => `Ventaja a ${years} años. Gana el mismo plan en los cuatro casos.`,
    debateTitle: 'Para discutirlo en la cena',
    cashArgument1: 'Sin hipoteca se duerme mejor. Es como una inversión sin riesgo que rinde lo que os cobraría el banco.',
    cashArgument2: 'La cuota hay que pagarla siempre, y la bolsa no sube siempre. Si vendéis con miedo en una caída, el otro plan se estropea.',
    mortgageArgument1: 'Tenéis dinero a mano. Con todo metido en la casa, un imprevisto grande obliga a pedir un préstamo o a vender.',
    mortgageArgument2: 'La cuota no sube con la inflación. Dentro de veinte años, el mismo recibo pesará menos.',
    housePriceNote: 'Lo que suba la vivienda no cambia el ganador: la casa es la misma en los dos planes.',
    title: '¿Al contado o con hipoteca?',
    description: 'Compara pagar una casa al contado con dar una entrada e invertir el resto.',
    language: 'Idioma',

    house: 'La casa',
    money: 'Nuestro dinero',
    loan: 'La hipoteca',
    unknowns: 'Lo que nadie sabe seguro',
    share: 'Copiar enlace con estos datos',
    copied: 'Enlace copiado',
    copyFromBar: 'Copia el enlace de la barra de direcciones',

    errorRange: (label, min, max, whole) => `Revisa «${label}»: debe estar entre ${min} y ${max}${whole ? ', sin decimales' : ''}.`,
    errorCash: needed => `Con esos ahorros no se puede pagar la casa al contado: hacen falta ${needed} con los gastos incluidos.`,
    errorUnknown: 'No se ha podido calcular. Revisa los datos e inténtalo de nuevo.',
    errorOffline: 'No hay conexión con el simulador. Comprueba que sigue en marcha.',

    cash: 'Al contado',
    mortgage: 'Hipoteca e invertir',
    tie: 'Empate',
    SHORT: 'Corto plazo',
    MEDIUM: 'Medio plazo',
    LONG: 'Largo plazo',

    scenariosTitle: '¿Y si las cosas no salen como esperamos?',
    PESSIMISTIC: rate => `Pesimista: ${rate} al año`,
    BASE: rate => `Lo previsto: ${rate} al año`,
    OPTIMISTIC: rate => `Optimista: ${rate} al año`,
    EARLY_CRASH: rate => `La bolsa cae un 35 % el primer año y luego ${rate}`,

    yearByYear: 'Año a año',
    chartOptions: 'Qué se muestra en el gráfico',
    netWorth: 'Patrimonio',
    available: 'Dinero disponible',
    netWorthHelp: 'Casa más inversiones y efectivo, menos la deuda y los impuestos de vender la inversión.',
    availableHelp: 'Efectivo más inversiones, descontados los impuestos de vender. No incluye la casa ni resta la deuda.',
    chartLabel: years => `Evolución en ${years} años. Usa las flechas para recorrer los años; los datos están también en la tabla.`,
    today: 'Hoy',
    year: 'Año',
    yearNumber: number => `Año ${number}`,
    showTable: 'Ver la tabla completa',
    netWorthCash: 'Patrimonio, contado',
    netWorthMortgage: 'Patrimonio, hipoteca',
    availableCash: 'Disponible, contado',
    availableMortgage: 'Disponible, hipoteca',
    debt: 'Deuda pendiente',

    footer: 'Simulación con rentabilidades constantes e impuestos del ahorro de España de 2026. Sirve para pensar, no es asesoramiento financiero.',
  },

  en: {
    locale: 'en-GB',
    instalmentReserve: 'Reserve for instalments',
    dayOneTitle: 'Where your savings go on day one',
    dayOneHelp: 'Whatever is not spent on the purchase or kept in the reserve is invested in one go. No money is added later.',
    dayHouse: 'The house',
    dayDownPayment: 'Down payment',
    dayCosts: 'Costs and taxes',
    dayReserve: 'Reserve for instalments',
    dayInvested: 'Invested in one go',
    reserveNone: payment => `The instalment is ${payment} a month. Without a reserve, some investments are sold every month to pay it.`,
    reserveLasts: (payment, years) => `The instalment is ${payment} a month. The reserve pays it for ${years} years. After that, some investments are sold every month to pay it.`,
    reserveCoversAll: payment => `The instalment is ${payment} a month. The reserve pays off the whole mortgage without touching the investments.`,
    runsOut: year => `With these figures, the savings run out in year ${year}. From then on the instalment would come out of your salary, and that money is subtracted from the mortgage plan.`,
    runsOutShort: year => `The savings run out in year ${year}`,
    intro: 'You have enough money to pay for the whole house. Do you pay for it today, or make a down payment, keep some for the instalments and invest the rest? Change the numbers and see what happens.',
    housePrice: 'Price',
    purchaseCostsRate: 'Costs and taxes',
    initialSavings: 'Savings today',
    downPaymentRate: 'Down payment',
    mortgageRate: 'Fixed interest rate',
    mortgageYears: 'Term',
    yearsUnit: 'yrs',
    investmentReturn: 'Investment return',
    propertyAppreciation: 'House price growth',
    inflation: 'Inflation',
    years: count => `${count} years`,
    verdictToday: 'Today both plans are level',
    verdictTie: years => `After ${years} years, it is a tie`,
    verdictCash: (years, amount) => `After ${years === 1 ? '1 year' : `${years} years`}, paying in cash wins by ${amount}`,
    verdictMortgage: (years, amount) => `After ${years === 1 ? '1 year' : `${years} years`}, the mortgage wins by ${amount}`,
    play: 'Watch the years go by',
    yearSlider: 'Year shown',
    horizonsLabel: 'Short, medium and long term',
    debtRow: 'Owed to the bank',
    paymentRow: 'Monthly instalment',
    sceneKey: coin => `Each coin is ${coin} of available money. The striped part of the house is still owed to the bank. The flag shows who is ahead.`,
    returnTitle: 'How much do investments have to return?',
    breakEven: (years, rate, amount) => `Over ${years} years, the mortgage pays off if investments return more than ${rate} a year. Move the circle to try it. Right now the gap is ${amount} in today’s money.`,
    noBreakEven: 'There is no reasonable return at which both plans tie.',
    tiesAt: rate => `Tie: ${rate}`,
    cashWins: 'Cash wins',
    mortgageWins: 'Mortgage wins',
    changes: years => `Lead after ${years} years. Careful: the winner depends on how the stock market behaves.`,
    holds: years => `Lead after ${years} years. The same plan wins in all four cases.`,
    debateTitle: 'To argue about over dinner',
    cashArgument1: 'It is easier to sleep without a mortgage. It is like a risk-free investment that returns what the bank would charge you.',
    cashArgument2: 'The instalment is always due, and the stock market does not always go up. If you panic and sell in a crash, the other plan falls apart.',
    mortgageArgument1: 'You have money at hand. With everything tied up in the house, a big surprise means borrowing or selling.',
    mortgageArgument2: 'The instalment does not rise with inflation. Twenty years from now, the same bill will weigh less.',
    housePriceNote: 'House price growth does not change the winner: the house is the same in both plans.',
    title: 'Pay in cash or take a mortgage?',
    description: 'Compare paying for a house in cash with making a down payment and investing the rest.',
    language: 'Language',

    house: 'The house',
    money: 'Our money',
    loan: 'The mortgage',
    unknowns: 'What nobody knows for sure',
    share: 'Copy a link with these figures',
    copied: 'Link copied',
    copyFromBar: 'Copy the link from the address bar',

    errorRange: (label, min, max, whole) => `Check “${label}”: it must be ${whole ? 'a whole number ' : ''}between ${min} and ${max}.`,
    errorCash: needed => `Those savings cannot pay for the house in cash: you need ${needed}, purchase costs included.`,
    errorUnknown: 'The calculation failed. Check the figures and try again.',
    errorOffline: 'Cannot reach the simulator. Check that it is still running.',

    cash: 'Pay in cash',
    mortgage: 'Mortgage and invest',
    tie: 'Tie',
    SHORT: 'Short term',
    MEDIUM: 'Medium term',
    LONG: 'Long term',

    scenariosTitle: 'What if things do not go as expected?',
    PESSIMISTIC: rate => `Pessimistic: ${rate} a year`,
    BASE: rate => `As expected: ${rate} a year`,
    OPTIMISTIC: rate => `Optimistic: ${rate} a year`,
    EARLY_CRASH: rate => `The market falls 35% in the first year, then ${rate}`,

    yearByYear: 'Year by year',
    chartOptions: 'What the chart shows',
    netWorth: 'Net worth',
    available: 'Available money',
    netWorthHelp: 'House plus investments and cash, minus the debt and the tax on selling the investments.',
    availableHelp: 'Cash plus investments, after the tax on selling them. It leaves out the house and does not subtract the debt.',
    chartLabel: years => `Evolution over ${years} years. Use the arrow keys to move through the years; the table has the same data.`,
    today: 'Today',
    year: 'Year',
    yearNumber: number => `Year ${number}`,
    showTable: 'Show the full table',
    netWorthCash: 'Net worth, cash',
    netWorthMortgage: 'Net worth, mortgage',
    availableCash: 'Available, cash',
    availableMortgage: 'Available, mortgage',
    debt: 'Remaining debt',

    footer: 'Simulation with constant returns and Spain’s 2026 tax on savings income. It is a thinking aid, not financial advice.',
  },
};

const STORAGE_KEY = 'language';

function initialLanguage() {
  const candidates = [new URLSearchParams(location.search).get('lang'), saved(), navigator.language.slice(0, 2)];
  return candidates.find(candidate => Object.hasOwn(TEXTS, candidate ?? '')) ?? 'en';
}

function saved() {
  try {
    return localStorage.getItem(STORAGE_KEY);
  } catch {
    return null; // Storage can be blocked; the page works without it.
  }
}

export let language = initialLanguage();

/** Text for a key. Texts with values in them take those values as arguments. */
export function t(key, ...values) {
  const text = TEXTS[language][key];
  return typeof text === 'function' ? text(...values) : text;
}

export function setLanguage(next) {
  language = next;
  try {
    localStorage.setItem(STORAGE_KEY, next);
  } catch { /* Not remembered, but still applied. */ }
  translatePage();
}

/** Fills every element marked with data-i18n or data-i18n-label. */
export function translatePage() {
  document.documentElement.lang = language;
  document.title = t('title');
  document.querySelector('meta[name="description"]').content = t('description');
  document.querySelectorAll('[data-i18n]').forEach(node => { node.textContent = t(node.dataset.i18n); });
  document.querySelectorAll('[data-i18n-label]').forEach(node => node.setAttribute('aria-label', t(node.dataset.i18nLabel)));
  document.querySelectorAll('[data-language]').forEach(node =>
    node.setAttribute('aria-pressed', String(node.dataset.language === language)));
}
