package planner.algorithms;

import edu.princeton.cs.algs4.Digraph;

/**
 * Independent checker used by the tests and the benchmark:
 * is a given sequence really a topological order of g, and is a cycle really a cycle?
 */
public final class OrderValidator {

    private OrderValidator() {
    }

    /** True if order is a permutation of 0..V-1 and every edge v -> w has v before w. O(V + E). */
    public static boolean isTopologicalOrder(Digraph g, int[] order) {
        if (order.length != g.V()) {
            return false;
        }
        int[] position = new int[g.V()];
        java.util.Arrays.fill(position, -1);
        for (int i = 0; i < order.length; i++) {
            int v = order[i];
            if (v < 0 || v >= g.V() || position[v] != -1) {
                return false;                      // out of range or listed twice
            }
            position[v] = i;
        }
        for (int v = 0; v < g.V(); v++) {
            for (int w : g.adj(v)) {
                if (position[v] > position[w]) {
                    return false;
                }
            }
        }
        return true;
    }

    /** True if cycle = [c0, c1, ..., ck = c0] with an edge between each consecutive pair. */
    public static boolean isCycle(Digraph g, int[] cycle) {
        if (cycle.length < 2 || cycle[0] != cycle[cycle.length - 1]) {
            return false;
        }
        for (int i = 0; i + 1 < cycle.length; i++) {
            boolean found = false;
            for (int w : g.adj(cycle[i])) {
                if (w == cycle[i + 1]) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }
}
