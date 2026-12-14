package com.UNGraduado.backend;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Supplier;

import com.UNGraduado.backend.datastructures.HashTable;
import com.UNGraduado.backend.datastructures.KahnSemesterCalculator;
import com.UNGraduado.backend.datastructures.LinkedList;
import com.UNGraduado.backend.datastructures.queue.MyQueueArrayList;
import com.UNGraduado.backend.models.Materia;
import com.UNGraduado.backend.models.PlanEstudio;
import com.UNGraduado.backend.models.Prerrequisito;

public class BenchmarkFinal {
    private static final int[] SIZES = {1_000, 10_000, 100_000, 1_000_000};
    private static final int WARMUP_RUNS = 3;
    private static final int MEASURED_RUNS = 10;
    private static final long POP_BACK_LIMIT_NANOS = 5_000_000_000L;
    private static volatile long resultSink;

    @FunctionalInterface
    private interface TimedOperation<T> {
        boolean run(T data, int n, long startedAtNanos) throws Exception;
    }

    private static final class BenchmarkResult {
        private final double averageMillis;
        private final boolean timedOut;

        private BenchmarkResult(double averageMillis, boolean timedOut) {
            this.averageMillis = averageMillis;
            this.timedOut = timedOut;
        }

        private String format() {
            return timedOut
                    ? "> 5000 (detenido)"
                    : String.format(Locale.ROOT, "%.3f", averageMillis);
        }
    }

    private static final class GraphInput {
        private final List<Materia> materias;
        private final List<Prerrequisito> prerrequisitos;

        private GraphInput(List<Materia> materias, List<Prerrequisito> prerrequisitos) {
            this.materias = materias;
            this.prerrequisitos = prerrequisitos;
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("# Promedios de 10 ejecuciones tras 3 calentamientos; tiempos en ms");
        System.out.println("# La preparación de datos queda fuera del tiempo; Kahn incluye la construcción interna del grafo.");
        System.out.println("| Estructura | Operación | N | Promedio (ms) |");
        System.out.println("|---|---|---:|---:|");

        boolean popBackStopped = false;
        int popBackStoppedAt = -1;

        for (int n : SIZES) {
            int[] randomizedKeys = shuffledKeys(n);
            printRow("HashTable", "Inserción", n, benchmark(
                    n,
                    HashTable<Integer, Integer>::new,
                    (table, size, startedAt) -> {
                        for (int i = 0; i < size; i++) {
                            table.put(i, i);
                        }
                        resultSink = table.size();
                        return true;
                    }));

            printRow("HashTable", "Búsqueda aleatoria", n, benchmark(
                    n,
                    () -> populatedHashTable(n),
                    (table, size, startedAt) -> {
                        long checksum = 0;
                        for (int key : randomizedKeys) {
                            Integer value = table.get(key);
                            if (value != null) {
                                checksum += value;
                            }
                        }
                        resultSink = checksum;
                        return true;
                    }));

            GraphInput graphInput = createRandomDagInput(n);
            KahnSemesterCalculator calculator = new KahnSemesterCalculator();
            printRow("Graph + KahnSemesterCalculator", "Construcción del grafo + cálculo", n, benchmark(
                    n,
                    () -> graphInput,
                    (input, size, startedAt) -> {
                        KahnSemesterCalculator.SemesterPlan plan =
                                calculator.calcularSemestresMinimos(input.materias, input.prerrequisitos, 5);
                        resultSink = plan.getMinSemesters() + (plan.hasCycle() ? 1 : 0);
                        return true;
                    }));

            printRow("MyQueueArrayList (capacidad 10)", "N enqueue + N dequeue", n, benchmark(
                    n,
                    () -> new MyQueueArrayList<Integer>(10),
                    (queue, size, startedAt) -> {
                        long checksum = 0;
                        for (int i = 0; i < size; i++) {
                            queue.enqueue(i);
                        }
                        for (int i = 0; i < size; i++) {
                            Integer value = queue.dequeue();
                            if (value != null) {
                                checksum += value;
                            }
                        }
                        resultSink = checksum;
                        return true;
                    }));

            printRow("LinkedList", "N pushBack", n, benchmark(
                    n,
                    LinkedList<Integer>::new,
                    (list, size, startedAt) -> {
                        for (int i = 0; i < size; i++) {
                            list.pushBack(i);
                        }
                        resultSink = list.size();
                        return true;
                    }));

            if (popBackStopped) {
                System.out.printf(
                        Locale.ROOT,
                        "| LinkedList | N popBack | %,d | Omitido (límite excedido en N=%,d) |%n",
                        n,
                        popBackStoppedAt);
            } else {
                BenchmarkResult popBackResult = benchmark(
                        n,
                        () -> populatedLinkedList(n),
                        (list, size, startedAt) -> {
                            for (int i = 0; i < size; i++) {
                                list.popBack();
                                if (size >= 100_000 && (i & 63) == 0
                                        && System.nanoTime() - startedAt >= POP_BACK_LIMIT_NANOS) {
                                    return false;
                                }
                            }
                            resultSink = list.size();
                            return true;
                        });
                printRow("LinkedList", "N popBack", n, popBackResult);
                if (popBackResult.timedOut) {
                    popBackStopped = true;
                    popBackStoppedAt = n;
                }
            }
        }
    }

    private static <T> BenchmarkResult benchmark(
            int n,
            Supplier<T> setup,
            TimedOperation<T> operation) throws Exception {
        long totalNanos = 0;
        int runs = WARMUP_RUNS + MEASURED_RUNS;
        for (int run = 0; run < runs; run++) {
            T data = setup.get();
            long startedAt = System.nanoTime();
            boolean completed = operation.run(data, n, startedAt);
            long elapsedNanos = System.nanoTime() - startedAt;
            if (!completed) {
                return new BenchmarkResult(0, true);
            }
            if (run >= WARMUP_RUNS) {
                totalNanos += elapsedNanos;
            }
        }
        return new BenchmarkResult(totalNanos / (double) MEASURED_RUNS / 1_000_000.0, false);
    }

    private static HashTable<Integer, Integer> populatedHashTable(int n) {
        HashTable<Integer, Integer> table = new HashTable<>();
        for (int i = 0; i < n; i++) {
            table.put(i, i);
        }
        return table;
    }

    private static LinkedList<Integer> populatedLinkedList(int n) {
        LinkedList<Integer> list = new LinkedList<>();
        for (int i = 0; i < n; i++) {
            list.pushBack(i);
        }
        return list;
    }

    private static int[] shuffledKeys(int n) {
        int[] keys = new int[n];
        for (int i = 0; i < n; i++) {
            keys[i] = i;
        }
        Random random = new Random(0x5EEDL + n);
        for (int i = n - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int key = keys[i];
            keys[i] = keys[j];
            keys[j] = key;
        }
        return keys;
    }

    private static GraphInput createRandomDagInput(int n) {
        PlanEstudio plan = new PlanEstudio();
        plan.setIdPlan(1);

        List<Materia> materias = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            materias.add(new Materia(i, "Materia_" + i, 3));
        }

        List<Prerrequisito> prerrequisitos = new ArrayList<>(3 * n);
        Random random = new Random(0xDADL + n);
        for (int v = 1; v < n; v++) {
            int count = Math.min(3, v);
            if (v >= n - 6) {
                count++;
            }
            int[] selected = new int[count];
            for (int i = 0; i < count; i++) {
                int u;
                boolean duplicate;
                do {
                    u = random.nextInt(v);
                    duplicate = false;
                    for (int j = 0; j < i; j++) {
                        if (selected[j] == u) {
                            duplicate = true;
                            break;
                        }
                    }
                } while (duplicate);
                selected[i] = u;
                prerrequisitos.add(new Prerrequisito(plan, materias.get(v), materias.get(u)));
            }
        }
        return new GraphInput(materias, prerrequisitos);
    }

    private static void printRow(String structure, String operation, int n, BenchmarkResult result) {
        System.out.printf(
                Locale.ROOT,
                "| %s | %s | %,d | %s |%n",
                structure,
                operation,
                n,
                result.format());
    }
}