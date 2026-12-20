package planner.tools;

import edu.princeton.cs.algs4.Digraph;
import planner.algorithms.DfsTopologicalSorter;
import planner.algorithms.KahnTopologicalSorter;

/**
 * Experiment for the report: the algs4 DFS classes (DirectedCycle, DepthFirstOrder) are
 * recursive, Kahn is iterative. With the DEFAULT thread stack, does either one fail?
 * Tested on random DAGs (E = 3V, shallow) and on a worst case: one long prerequisite chain
 * 0 -> 1 -> 2 -> ... -> V-1, where the DFS recursion depth equals V.
 *
 * Run:  java -cp "lib/algs4.jar;out" planner.tools.StackDepthCheck
 */
public final class StackDepthCheck {
    public static void main(String[] args) {
        for (int V : new int[] {64_000, 128_000, 256_000, 512_000}) {
            Digraph g = CurriculumGenerator.randomDag(V, 3 * V, 7L * V);
            System.out.println("random V=" + V + " DFS: " + run(() -> new DfsTopologicalSorter().sort(g))
                    + "  Kahn: " + run(() -> new KahnTopologicalSorter().sort(g)));
        }
        for (int V : new int[] {5_000, 10_000, 20_000, 100_000}) {
            Digraph chain = new Digraph(V);
            for (int v = 0; v + 1 < V; v++) chain.addEdge(v, v + 1);
            System.out.println("chain V=" + V + " DFS: " + run(() -> new DfsTopologicalSorter().sort(chain))
                    + "  Kahn: " + run(() -> new KahnTopologicalSorter().sort(chain)));
        }
    }
    static String run(Runnable r) {
        try { r.run(); return "ok"; } catch (StackOverflowError e) { return "StackOverflowError"; }
    }
}
