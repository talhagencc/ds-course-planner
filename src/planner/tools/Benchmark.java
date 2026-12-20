package planner.tools;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Out;
import planner.algorithms.DfsTopologicalSorter;
import planner.algorithms.KahnTopologicalSorter;
import planner.algorithms.OrderValidator;
import planner.algorithms.SortResult;
import planner.algorithms.TopologicalSorter;

import java.util.Arrays;

/**
 * Measures the running time of the DFS-based and the Kahn topological sort on random
 * DAGs of increasing size (E = 3V) and writes the table to results/benchmark.csv.
 *
 * Method: for every size the same graph is given to both algorithms; each algorithm runs
 * a few warm-up rounds (JIT compilation) and then RUNS timed rounds; the MEDIAN time is
 * reported (robust against garbage-collection pauses). Every result is checked with
 * OrderValidator, so a fast but wrong algorithm would be noticed.
 *
 * The algs4 DFS classes are recursive, so the measurements run in a thread with a 1 GB
 * stack to be safe. The random DAGs used here are shallow and also work with the default
 * stack; a long prerequisite chain does not (see StackDepthCheck and the report).
 *
 * Run:  java -cp "lib/algs4.jar;out" planner.tools.Benchmark
 */
public final class Benchmark {

    private static final int[] SIZES = {1_000, 2_000, 4_000, 8_000, 16_000, 32_000, 64_000, 128_000, 256_000, 512_000};
    private static final int WARMUP = 3;
    private static final int RUNS = 7;

    private Benchmark() {
    }

    public static void main(String[] args) throws InterruptedException {
        java.util.Locale.setDefault(java.util.Locale.US);
        Thread worker = new Thread(null, Benchmark::run, "benchmark", 1L << 30);
        worker.start();
        worker.join();
    }

    private static void run() {
        TopologicalSorter[] sorters = {new DfsTopologicalSorter(), new KahnTopologicalSorter()};
        Out csv = new Out("results/benchmark.csv");
        csv.println("V,E,dfs_ms,kahn_ms,ratio_dfs_over_kahn");
        System.out.printf("%9s %10s %14s %14s %8s%n", "V", "E", "DFS (ms)", "Kahn (ms)", "DFS/Kahn");
        for (int V : SIZES) {
            int E = 3 * V;
            Digraph g = CurriculumGenerator.randomDag(V, E, 7L * V);
            double[] median = new double[sorters.length];
            for (int s = 0; s < sorters.length; s++) {
                median[s] = medianMillis(sorters[s], g);
            }
            System.out.printf("%9d %10d %14.3f %14.3f %8.2f%n", V, E, median[0], median[1], median[0] / median[1]);
            csv.printf("%d,%d,%.4f,%.4f,%.3f%n", V, E, median[0], median[1], median[0] / median[1]);
        }
        csv.close();

        // cycle detection time on the same sizes (graph = DAG + one back edge)
        System.out.println();
        System.out.printf("%9s %10s %18s %18s%n", "V", "E", "DFS cycle (ms)", "Kahn cycle (ms)");
        Out csv2 = new Out("results/benchmark_cycle.csv");
        csv2.println("V,E,dfs_ms,kahn_ms");
        for (int V : SIZES) {
            Digraph g = CurriculumGenerator.withCycle(CurriculumGenerator.randomDag(V, 3 * V, 11L * V), 5L);
            double d = medianMillis(sorters[0], g);
            double k = medianMillis(sorters[1], g);
            System.out.printf("%9d %10d %18.3f %18.3f%n", V, g.E(), d, k);
            csv2.printf("%d,%d,%.4f,%.4f%n", V, g.E(), d, k);
        }
        csv2.close();
        System.out.println("\nWrote results/benchmark.csv and results/benchmark_cycle.csv");
    }

    private static double medianMillis(TopologicalSorter sorter, Digraph g) {
        for (int i = 0; i < WARMUP; i++) {
            check(sorter, g, sorter.sort(g));
        }
        double[] t = new double[RUNS];
        for (int i = 0; i < RUNS; i++) {
            long start = System.nanoTime();
            SortResult r = sorter.sort(g);
            t[i] = (System.nanoTime() - start) / 1e6;
            check(sorter, g, r);
        }
        Arrays.sort(t);
        return t[RUNS / 2];
    }

    private static void check(TopologicalSorter sorter, Digraph g, SortResult r) {
        boolean ok = r.hasOrder() ? OrderValidator.isTopologicalOrder(g, r.order()) : OrderValidator.isCycle(g, r.cycle());
        if (!ok) {
            throw new IllegalStateException(sorter.name() + " returned an invalid result!");
        }
    }
}
