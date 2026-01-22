import java.util.*;

/**
 * Problema: Mochila 0/1 con dos restricciones (capacidad y presupuesto).
 * - Cada producto tiene: valor (beneficio), peso (capacidad consumida), costo (presupuesto consumido).
 * - Objetivo: maximizar el valor total sin exceder capacidad ni presupuesto.
 *
 * NOTA: Este archivo contiene tres enfoques:
 *  1) Recursivo (sin memoización)
 *  2) Top-Down (con memoización)
 *  3) Bottom-Up (tabulación)
 *
 * Además:
 *  - Reconstrucción de la selección óptima.
 *  - Pruebas y benchmarking.
 *
 * Importante:
 *  - Los parámetros capacidad y presupuesto se consideran enteros no negativos.
 *  - La complejidad espacial crece con O(n * capacidad * presupuesto) para DP.
 *  - Si capacidad o presupuesto son grandes, considerar escalado (p. ej. dividir ambos por un factor).
 */
public class Knapsack2D {

    public static class Product {
        public final String name;
        public final int weight;   // capacidad consumida
        public final int cost;     // presupuesto consumido
        public final int value;    // beneficio

        public Product(String name, int weight, int cost, int value) {
            this.name = name;
            this.weight = weight;
            this.cost = cost;
            this.value = value;
        }

        @Override
        public String toString() {
            return String.format("%s(w=%d,c=%d,v=%d)", name, weight, cost, value);
        }
    }

    public static class Result {
        public final int maxValue;
        public final List<Integer> chosenIndices;

        public Result(int maxValue, List<Integer> chosenIndices) {
            this.maxValue = maxValue;
            this.chosenIndices = chosenIndices;
        }
    }

    // =========================
    // 1) Recursivo sin memoización
    // =========================
    public static class RecursiveSolver {

        /**
         * Devuelve el mejor valor y la lista de índices elegidos, usando recursion pura (exponencial).
         * Adecuado solo para n pequeño.
         */
        public Result solve(List<Product> items, int capacity, int budget) {
            return solveRec(items, 0, capacity, budget);
        }

        private Result solveRec(List<Product> items, int i, int capacity, int budget) {
            if (i == items.size() || capacity <= 0 || budget <= 0) {
                return new Result(0, new ArrayList<>());
            }

            // Opción 1: no tomar item i
            Result skip = solveRec(items, i + 1, capacity, budget);

            // Opción 2: tomar item i (si cabe)
            Product p = items.get(i);
            Result take = new Result(Integer.MIN_VALUE, Collections.emptyList());
            if (p.weight <= capacity && p.cost <= budget) {
                Result sub = solveRec(items, i + 1, capacity - p.weight, budget - p.cost);
                if (sub.maxValue != Integer.MIN_VALUE) {
                    List<Integer> chosen = new ArrayList<>(sub.chosenIndices);
                    chosen.add(i);
                    take = new Result(sub.maxValue + p.value, chosen);
                }
            }

            if (take.maxValue > skip.maxValue) {
                return take;
            } else {
                return skip;
            }
        }
    }

    // =========================
    // 2) Top-Down con memoización
    // =========================
    public static class TopDownSolver {
        private int[][][] memo;  // memo[i][w][b] = mejor valor usando items desde i con capacidad w y presupuesto b
        private List<Product> items;

        public Result solve(List<Product> items, int capacity, int budget) {
            this.items = items;
            int n = items.size();
            memo = new int[n + 1][capacity + 1][budget + 1];
            for (int i = 0; i <= n; i++) {
                for (int w = 0; w <= capacity; w++) {
                    Arrays.fill(memo[i][w], -1);
                }
            }
            int best = dfs(0, capacity, budget);

            // Reconstrucción de elección
            List<Integer> chosen = reconstruct(best, capacity, budget);
            return new Result(best, chosen);
        }

        private int dfs(int i, int w, int b) {
            if (i == items.size() || w == 0 || b == 0) return 0;
            if (memo[i][w][b] != -1) return memo[i][w][b];

            // Opción saltar
            int res = dfs(i + 1, w, b);

            // Opción tomar
            Product p = items.get(i);
            if (p.weight <= w && p.cost <= b) {
                res = Math.max(res, p.value + dfs(i + 1, w - p.weight, b - p.cost));
            }
            memo[i][w][b] = res;
            return res;
        }

        private List<Integer> reconstruct(int best, int capacity, int budget) {
            List<Integer> chosen = new ArrayList<>();
            int i = 0, w = capacity, b = budget;
            while (i < items.size() && w >= 0 && b >= 0) {
                int cur = memo[i][w][b];
                if (cur == -1) break; // seguridad
                int skip = memo[i + 1][w][b];
                if (skip == -1) skip = dfs(i + 1, w, b); // en caso no calculado

                if (cur == skip) {
                    // No tomamos el item i
                    i++;
                } else {
                    // Intentamos verificar si tomarlo explica el valor
                    Product p = items.get(i);
                    if (p.weight <= w && p.cost <= b) {
                        int takeNext = dfs(i + 1, w - p.weight, b - p.cost);
                        if (cur == p.value + takeNext) {
                            chosen.add(i);
                            w -= p.weight;
                            b -= p.cost;
                            i++;
                        } else {
                            i++; // fallback
                        }
                    } else {
                        i++; // no cabe, avanzar
                    }
                }
            }
            return chosen;
        }
    }

    // =========================
    // 3) Bottom-Up (tabulación)
    // =========================
    public static class BottomUpSolver {
        /**
         * dp[i][w][b] = mejor valor usando primeros i items con capacidad w y presupuesto b
         * i en [0..n], w en [0..W], b en [0..B]
         */
        public Result solve(List<Product> items, int capacity, int budget) {
            int n = items.size();
            int[][][] dp = new int[n + 1][capacity + 1][budget + 1];

            for (int i = 1; i <= n; i++) {
                Product p = items.get(i - 1);
                for (int w = 0; w <= capacity; w++) {
                    for (int b = 0; b <= budget; b++) {
                        int best = dp[i - 1][w][b]; // no tomar
                        if (p.weight <= w && p.cost <= b) {
                            best = Math.max(best, dp[i - 1][w - p.weight][b - p.cost] + p.value);
                        }
                        dp[i][w][b] = best;
                    }
                }
            }

            int best = dp[n][capacity][budget];
            List<Integer> chosen = reconstruct(dp, items, capacity, budget);
            return new Result(best, chosen);
        }

        private List<Integer> reconstruct(int[][][] dp, List<Product> items, int capacity, int budget) {
            List<Integer> chosen = new ArrayList<>();
            int i = items.size();
            int w = capacity, b = budget;
            while (i > 0 && w >= 0 && b >= 0) {
                if (dp[i][w][b] == dp[i - 1][w][b]) {
                    // no tomamos el item i-1
                    i--;
                } else {
                    // tomamos el item i-1
                    Product p = items.get(i - 1);
                    chosen.add(i - 1);
                    w -= p.weight;
                    b -= p.cost;
                    i--;
                }
            }
            Collections.reverse(chosen);
            return chosen;
        }
    }

    // =========================
    // Utilidades
    // =========================
    public static int totalValue(List<Product> items, List<Integer> chosen) {
        int sum = 0;
        for (int idx : chosen) sum += items.get(idx).value;
        return sum;
    }

    public static int totalWeight(List<Product> items, List<Integer> chosen) {
        int sum = 0;
        for (int idx : chosen) sum += items.get(idx).weight;
        return sum;
    }

    public static int totalCost(List<Product> items, List<Integer> chosen) {
        int sum = 0;
        for (int idx : chosen) sum += items.get(idx).cost;
        return sum;
    }

    public static void printResult(String title, List<Product> items, int capacity, int budget, Result r) {
        System.out.println("== " + title + " ==");
        System.out.println("Capacidad: " + capacity + ", Presupuesto: " + budget);
        System.out.println("Valor óptimo: " + r.maxValue);
        List<String> names = new ArrayList<>();
        for (int idx : r.chosenIndices) names.add(items.get(idx).name);
        System.out.println("Productos elegidos (" + r.chosenIndices.size() + "): " + names);
        System.out.println("Peso total: " + totalWeight(items, r.chosenIndices) +
                ", Costo total: " + totalCost(items, r.chosenIndices) +
                ", Valor total: " + totalValue(items, r.chosenIndices));
        System.out.println();
    }

    public static List<Product> sampleDataSmall() {
        return Arrays.asList(
                new Product("A", 3, 4, 8),
                new Product("B", 4, 5, 10),
                new Product("C", 7, 10, 14),
                new Product("D", 8, 11, 18),
                new Product("E", 9, 13, 20),
                new Product("F", 2, 2, 5)
        );
    }

    public static List<Product> sampleDataMedium() {
        return Arrays.asList(
                new Product("P1", 2, 3, 6),
                new Product("P2", 2, 2, 5),
                new Product("P3", 6, 7, 12),
                new Product("P4", 5, 4, 10),
                new Product("P5", 4, 6, 8),
                new Product("P6", 7, 10, 13),
                new Product("P7", 3, 3, 7),
                new Product("P8", 9, 12, 20),
                new Product("P9", 1, 1, 2),
                new Product("P10", 4, 5, 9)
        );
    }

    public static List<Product> randomData(int n, int maxWeight, int maxCost, int maxValue, long seed) {
        Random rnd = new Random(seed);
        List<Product> list = new ArrayList<>(n);
        for (int i = 1; i <= n; i++) {
            int w = 1 + rnd.nextInt(Math.max(1, maxWeight));
            int c = 1 + rnd.nextInt(Math.max(1, maxCost));
            int v = 1 + rnd.nextInt(Math.max(1, maxValue));
            list.add(new Product("R" + i, w, c, v));
        }
        return list;
    }

    public static void analyzeComplexity() {
        System.out.println("Complejidad:");
        System.out.println("- Recursivo (sin memo): Tiempo O(2^n), Espacio O(n) por la pila.");
        System.out.println("- Top-Down DP: Tiempo O(n * Capacidad * Presupuesto), Espacio O(n * Capacidad * Presupuesto) para memo.");
        System.out.println("- Bottom-Up DP: Tiempo O(n * Capacidad * Presupuesto), Espacio O(n * Capacidad * Presupuesto) para la tabla.");
        System.out.println("Sugerencia: Para instancias grandes, escalar capacidad/presupuesto o usar heurísticas.");
        System.out.println();
    }

    public static void main(String[] args) {
        // Ejemplos de datos
        List<Product> small = sampleDataSmall();
        int capSmall = 15;
        int budSmall = 20;

        List<Product> medium = sampleDataMedium();
        int capMedium = 20;
        int budMedium = 22;

        List<Product> random = randomData(18, 9, 9, 20, 12345L);
        int capRandom = 30;
        int budRandom = 28;

        analyzeComplexity();

        // 1) Recursivo
        {
            RecursiveSolver solver = new RecursiveSolver();

            long t0 = System.nanoTime();
            Result r1 = solver.solve(small, capSmall, budSmall);
            long t1 = System.nanoTime();
            printResult("Recursivo - small", small, capSmall, budSmall, r1);
            System.out.printf("Tiempo: %.3f ms%n%n", (t1 - t0) / 1e6);

            // Nota: Evitar usar recursivo puro en 'medium' y 'random' grandes por tiempo exponencial.
        }

        // 2) Top-Down (memo)
        {
            TopDownSolver solver = new TopDownSolver();

            long t0 = System.nanoTime();
            Result r1 = solver.solve(small, capSmall, budSmall);
            long t1 = System.nanoTime();
            printResult("Top-Down DP - small", small, capSmall, budSmall, r1);
            System.out.printf("Tiempo: %.3f ms%n%n", (t1 - t0) / 1e6);

            long t2 = System.nanoTime();
            Result r2 = solver.solve(medium, capMedium, budMedium);
            long t3 = System.nanoTime();
            printResult("Top-Down DP - medium", medium, capMedium, budMedium, r2);
            System.out.printf("Tiempo: %.3f ms%n%n", (t3 - t2) / 1e6);

            long t4 = System.nanoTime();
            Result r3 = solver.solve(random, capRandom, budRandom);
            long t5 = System.nanoTime();
            printResult("Top-Down DP - random", random, capRandom, budRandom, r3);
            System.out.printf("Tiempo: %.3f ms%n%n", (t5 - t4) / 1e6);
        }

        // 3) Bottom-Up (tabulación)
        {
            BottomUpSolver solver = new BottomUpSolver();

            long t0 = System.nanoTime();
            Result r1 = solver.solve(small, capSmall, budSmall);
            long t1 = System.nanoTime();
            printResult("Bottom-Up DP - small", small, capSmall, budSmall, r1);
            System.out.printf("Tiempo: %.3f ms%n%n", (t1 - t0) / 1e6);

            long t2 = System.nanoTime();
            Result r2 = solver.solve(medium, capMedium, budMedium);
            long t3 = System.nanoTime();
            printResult("Bottom-Up DP - medium", medium, capMedium, budMedium, r2);
            System.out.printf("Tiempo: %.3f ms%n%n", (t3 - t2) / 1e6);

            long t4 = System.nanoTime();
            Result r3 = solver.solve(random, capRandom, budRandom);
            long t5 = System.nanoTime();
            printResult("Bottom-Up DP - random", random, capRandom, budRandom, r3);
            System.out.printf("Tiempo: %.3f ms%n%n", (t5 - t4) / 1e6);
        }

        System.out.println("Nota: Si realmente se requiere 'incluir parcialmente' productos, la variante es fraccional y no se resuelve con DP estándar. Con dos restricciones, se requiere PL o técnicas avanzadas.");
    }
}