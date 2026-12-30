# Simulador de hipoteca para convencer a tu mujer

[English](README.md) | **Español**

Tenéis ahorros para pagar una casa al contado. ¿Os conviene?

Esta herramienta compara dos formas de usar el mismo dinero:

- **Al contado:** se paga la casa hoy y se invierte lo que sobre.
- **Hipoteca e invertir:** se da una entrada, se aparta una reserva para las cuotas y el resto se invierte de golpe.

Dos casas, una por plan, cambian mientras pasan 30 años: se ve qué parte está pagada y cuánto dinero se acumula al lado. El simulador enseña qué plan deja más patrimonio a 5, 15 y 30 años, y lo fácil que es que cambie la respuesta. Cuando gana pagar al contado, lo dice.

![El simulador en el año 12: una casa azul pagada al contado y otra naranja que en parte se debe al banco, cada una junto a sus pilas de monedas](docs/screenshot.png)

## Cómo ejecutar la aplicación

Necesitas el [JDK 21 o posterior](https://adoptium.net/). Maven se descarga solo. Primero, descarga el proyecto:

```bash
git clone https://github.com/juanvrz/wife-convincing-mortgage-simulator.git
cd wife-convincing-mortgage-simulator
```

### Opción 1: en Windows, con doble clic

La variable `JAVA_HOME` tiene que apuntar al JDK. El programa se genera una sola vez:

1. Haz doble clic en `desktop/Crear ejecutable.cmd` y espera a que termine.
2. Abre `dist/simulator/simulator.exe`.

El navegador se abre solo. Mientras el simulador funciona hay una ventana pequeña abierta; al cerrarla se apaga todo.

El programa lleva su propio Java, así que puedes copiar la carpeta `simulator` entera a otro PC con Windows. El `.exe` no funciona sin los archivos que tiene al lado. Es posible que Windows muestre un aviso, porque el programa no está firmado.

### Opción 2: desde la terminal

En Windows (PowerShell):

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

En macOS o Linux:

```bash
cd backend
./mvnw spring-boot:run
```

Después abre <http://localhost:8080>. Para apagarlo, pulsa `Ctrl + C` en la terminal.

La página está en español y en inglés. Usa el idioma del navegador y se cambia con dos botones.

## Qué sale con el ejemplo inicial

Una casa de 250.000 €, 300.000 € de ahorros, un 20 % de entrada, 50.000 € de reserva para las cuotas y una hipoteca a 30 años al 3,07 %. Tras 25.000 € de gastos de compra, quedan 175.000 € para invertir el primer día. La ventaja es la del plan ganador a los 30 años, en euros de entonces.

| La inversión rinde | Gana a los 30 años | Ventaja |
|---|---|---|
| 2 % al año | Al contado | 71.152 € |
| 5 % al año | Hipoteca e invertir | 76.512 € |
| 8 % al año | Hipoteca e invertir | 455.635 € |
| −35 % el primer año, luego 5 % al año | Al contado | 107.398 € |

El plan con hipoteca necesita cerca de un 3,8 % al año para empatar. Es más que el 3,07 % de la hipoteca porque las ganancias pagan impuestos y la reserva no rinde nada.

## Por qué la comparación es justa

- Los dos planes empiezan con los mismos ahorros y no se añade dinero después.
- Los dos usan el mismo código. Solo cambian el préstamo y la reserva para pagarlo.
- Si los ahorros se acaban antes que la hipoteca, las cuotas que salgan del sueldo se le restan al plan con hipoteca.
- El patrimonio se cuenta después de los impuestos de vender la inversión.

En [docs/MODEL.md](docs/MODEL.md) (en inglés) están las fórmulas, los supuestos y lo que queda fuera del modelo.

## API

`POST /api/simulations`, con los porcentajes en tanto por uno:

```bash
curl http://localhost:8080/api/simulations -H "Content-Type: application/json" -d '{
  "housePrice": 250000, "purchaseCostsRate": 0.10, "initialSavings": 300000,
  "downPaymentRate": 0.20, "mortgageRate": 0.0307,
  "mortgageYears": 30, "investmentReturn": 0.05, "propertyAppreciation": 0.02,
  "inflation": 0.02, "instalmentReserve": 50000, "simulationYears": 30 }'
```

Los errores llevan un `code`: `INVALID_INPUT` (400) o `CANNOT_BUY_IN_CASH` (422). `GET /api/health` devuelve `ok`.

## Dónde está cada cosa

```
backend/   motor en Java, API REST y tests
  src/main/resources/static/   la página web (HTML, CSS y JavaScript)
desktop/   script e icono del programa de Windows
docs/      el modelo y cómo se hizo el proyecto
```

No hay un proyecto `frontend/` aparte. La página son unos pocos archivos que no hay que compilar, y Spring Boot sirve lo que haya en `static/`, así que un solo programa lo ejecuta todo.

## Tests

```bash
cd backend
./mvnw clean test      # Windows: .\mvnw.cmd clean test
```

GitHub Actions los ejecuta en cada push y genera el programa de Windows.

## Hecho con Claude Code

Java 21, Spring Boot y HTML, CSS y JavaScript sin frameworks. En [docs/BUILT_WITH_CLAUDE.md](docs/BUILT_WITH_CLAUDE.md) (en inglés) se explica quién decidió qué y cómo se comprobó el resultado.

Sirve para pensar, no es asesoramiento financiero.
