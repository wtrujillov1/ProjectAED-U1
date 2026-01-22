# Documentación: Mochila 0/1 con doble restricción (capacidad y presupuesto) en Java

Autor: wtrujillov1  
Fecha: 2026-01-22

## Resumen

Este proyecto implementa el problema de la mochila 0/1 con dos restricciones:
- Capacidad de almacenamiento (peso total).
- Presupuesto disponible (costo total).

Cada producto posee `valor`, `peso` y `costo`. El objetivo es maximizar el valor total sin exceder la capacidad ni el presupuesto.  
Se incluyen tres enfoques:

1. Recursivo (sin memoización).
2. Programación dinámica Top‑Down (con memoización).
3. Programación dinámica Bottom‑Up (tabulación).

Además:
- Reconstrucción de la combinación óptima de productos.
- Banco de pruebas con datasets pequeños, medianos y aleatorios.
- Medición de tiempos y análisis de complejidad.

Nota: Si se requiere permitir tomar productos “parcialmente”, ese es el problema fraccional. Con una sola restricción, se resuelve vorazmente; con dos restricciones, se requiere optimización lineal u otras técnicas. Esta implementación cubre la variante 0/1.

---

## Formulación del problema

Dada una lista de `n` productos `i = 1..n`, cada uno con:
- `value[i]` (beneficio),
- `weight[i]` (peso/capacidad consumida),
- `cost[i]` (costo/presupuesto consumido),

y límites `W` (capacidad) y `B` (presupuesto), seleccionar un subconjunto `S` que maximice:

- Maximización: `sum_{i in S} value[i]`
- Sujeto a:
  - `sum_{i in S} weight[i] <= W`
  - `sum_{i in S} cost[i] <= B`
  - Decisión 0/1: `i ∈ S` o `i ∉ S` (no se permiten fracciones).

---

## Enfoques implementados

### 1) Recursivo (sin memoización)
- Explora todas las combinaciones: para cada producto, decidir tomar o no tomar.
- Complejidad temporal: O(2^n)
- Complejidad espacial: O(n) (profundidad de la pila)
- Útil solo para `n` pequeño.

### 2) Top‑Down (DP con memoización)
- Función `dfs(i, w, b)` devuelve el mejor valor usando items desde `i` con capacidad `w` y presupuesto `b`.
- Memoización en `memo[i][w][b]`.
- Complejidad temporal: O(n · W · B)
- Complejidad espacial: O(n · W · B)

Incluye reconstrucción de la solución comparando decisiones de tomar/saltar.

### 3) Bottom‑Up (tabulación)
- `dp[i][w][b]`: mejor valor usando los primeros `i` productos con capacidad `w` y presupuesto `b`.
- Transición:
  - `dp[i][w][b] = max( dp[i-1][w][b], dp[i-1][w - weight[i]][b - cost[i]] + value[i] )` si cabe.
- Complejidad temporal: O(n · W · B)
- Complejidad espacial: O(n · W · B)

Incluye reconstrucción de la solución recorriendo la tabla hacia atrás.

---

## Estructura del código

Archivo principal: `Knapsack2D.java`  
Clases:

- `Product`: modelo de producto (`name`, `weight`, `cost`, `value`).
- `Result`: resultado (`maxValue`, `chosenIndices`).
- `RecursiveSolver`: enfoque recursivo simple.
- `TopDownSolver`: DP con memoización y reconstrucción.
- `BottomUpSolver`: DP tabulada y reconstrucción.
- Utilidades:
  - Cálculos de totales (`totalValue`, `totalWeight`, `totalCost`).
  - Impresión de resultados.
  - Generación de datasets (`sampleDataSmall`, `sampleDataMedium`, `randomData`).
  - `analyzeComplexity()` para imprimir complejidad.

El método `main` ejecuta:
- Análisis de complejidad.
- Pruebas con tres datasets.
- Medición de tiempos (nanosegundos → milisegundos).

---

## Uso

### Requisitos
- Java 8+ (recomendado Java 11 o superior).

### Compilación y ejecución
```bash
javac Knapsack2D.java
java Knapsack2D
```

El programa mostrará:
- Capacidad y presupuesto.
- Valor óptimo.
- Lista de productos elegidos.
- Totales de peso, costo y valor.
- Tiempos de ejecución por enfoque/dataset.

### Parámetros de ejemplo (ya en el código)
- Dataset `small`: `capSmall = 15`, `budSmall = 20`
- Dataset `medium`: `capMedium = 20`, `budMedium = 22`
- Dataset `random`: 18 productos aleatorios (`seed = 12345`), `capRandom = 30`, `budRandom = 28`

Para cambiar los datasets, edite las llamadas en `main` o ajuste los límites y la semilla.

---

## Ejemplo de salida (ilustrativo)

```
Complejidad:
- Recursivo (sin memo): Tiempo O(2^n), Espacio O(n) por la pila.
- Top-Down DP: Tiempo O(n * Capacidad * Presupuesto), Espacio O(n * Capacidad * Presupuesto) para memo.
- Bottom-Up DP: Tiempo O(n * Capacidad * Presupuesto), Espacio O(n * Capacidad * Presupuesto) para la tabla.
Sugerencia: Para instancias grandes, escalar capacidad/presupuesto o usar heurísticas.

== Recursivo - small ==
Capacidad: 15, Presupuesto: 20
Valor óptimo: 33
Productos elegidos (3): [B, D, F]
Peso total: 14, Costo total: 18, Valor total: 33

Tiempo: 0.742 ms

== Top-Down DP - small ==
Capacidad: 15, Presupuesto: 20
Valor óptimo: 33
Productos elegidos (3): [B, D, F]
Peso total: 14, Costo total: 18, Valor total: 33

Tiempo: 0.523 ms

== Top-Down DP - medium ==
Capacidad: 20, Presupuesto: 22
Valor óptimo: 37
Productos elegidos (4): [P2, P4, P7, P10]
Peso total: 14, Costo total: 14, Valor total: 37

Tiempo: 2.314 ms

== Top-Down DP - random ==
Capacidad: 30, Presupuesto: 28
Valor óptimo: 60
Productos elegidos (6): [R1, R4, R7, R9, R12, R16]
Peso total: 29, Costo total: 27, Valor total: 60

Tiempo: 5.881 ms

== Bottom-Up DP - small ==
...
```

Nota: Los valores exactos dependen de los datos y la semilla; la salida anterior es solo ilustrativa.

---

## Complejidad y rendimiento

- Recursivo:
  - Tiempo: O(2^n)
  - Espacio: O(n)

- Top‑Down y Bottom‑Up:
  - Tiempo: O(n · W · B)
  - Espacio: O(n · W · B)
  - Si `W` y `B` son grandes, la memoria puede ser significativa.
  - Sugerencias:
    - Escalar `W` y `B` (p. ej., dividir por un factor común o granularidad mínima).
    - Usar DP con compresión espacial:
      - Posible reducir a `dp[w][b]` recorriendo `i` y actualizando `w` y `b` en orden decreciente; para reconstrucción, mantener “predecesores” o reaplicar decisiones.
    - Heurísticas o metaheurísticas para instancias muy grandes.

---

## Validaciones y casos borde

- Productos con `weight` o `cost` mayor que los límites no serán seleccionables.
- Si `W <= 0` o `B <= 0`, el resultado es 0 (vacío).
- Si la lista de productos es vacía, el resultado es 0.
- Evitar enteros negativos en `weight`, `cost` o `value`.
- Si los límites (`W`, `B`) son muy altos, considerar escalado y/o compresión espacial.

---

## Extensiones y personalización

- Entrada desde archivo o stdin:
  - Se puede añadir un parser para leer `n`, `W`, `B` y luego `name, weight, cost, value` por línea.
- Exportar resultados:
  - CSV/JSON con productos seleccionados y métricas.
- Variante fraccional:
  - Con una sola restricción (capacidad), se resuelve por orden de `value/weight` (greedy).
  - Con doble restricción, el enfoque greedy simple no es óptimo; se recomienda formulación de programación lineal y uso de un solver (p. ej. simplex o enteros mixtos si se requiere 0/1).
- Pruebas unitarias:
  - Integrar JUnit para validar resultados en casos pequeños conocidos.

---

## Generación de Javadoc (opcional)

Para generar documentación Javadoc del código:
```bash
javadoc -d docs Knapsack2D.java
```
Esto creará documentación HTML en el directorio `docs/`.

---

## Preguntas frecuentes (FAQ)

- ¿Por qué no se permite tomar fracciones de productos?
  - Porque esta implementación aborda la variante 0/1. La variante fraccional requiere otra técnica (greedy con una restricción, PL con múltiples).
- ¿Qué pasa si `W` y `B` son muy grandes?
  - La memoria y tiempo de DP pueden ser prohibitivos. Use escalado, compresión espacial, heurísticas o solvers especializados.
- ¿Cómo reconstruyen la solución?
  - En Top‑Down: comparando la decisión de tomar/saltar que reproduce el valor memoizado.
  - En Bottom‑Up: recorriendo la tabla desde `(n, W, B)` hacia atrás y detectando cuándo un item fue tomado.

---

## Licencia

Este material puede utilizarse con fines educativos y de evaluación.  
Para uso comercial o distribución, por favor especifique la licencia deseada (por ejemplo, MIT, Apache‑2.0) y se añadirá el archivo `LICENSE`.
