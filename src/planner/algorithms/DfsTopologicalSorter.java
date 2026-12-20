package planner.algorithms;

import edu.princeton.cs.algs4.DepthFirstOrder;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.DirectedCycle;

/**
 * Approach 1 - DFS-based topological sort, using the algs4 LIBRARY classes.
 *
 *  1. DirectedCycle runs a DFS and keeps the vertices of the current path on a stack;
 *     an edge back to a vertex on that stack closes a cycle.
 *  2. If there is no cycle, DepthFirstOrder runs a DFS and records reverse postorder:
 *     a vertex is finished only after everything reachable from it is finished, so in
 *     reverse postorder every edge v -> w has v before w.
 *
 * Time O(V + E) for each of the two passes, extra space O(V).
 * Note: both algs4 classes are RECURSIVE, so the recursion depth equals the longest DFS
 * path. On very deep graphs this needs a large thread stack (see Benchmark).
 */
public class DfsTopologicalSorter implements TopologicalSorter {

    @Override
    public String name() {
        return "DFS (algs4 DepthFirstOrder)";
    }

    @Override
    public SortResult sort(Digraph g) {
        DirectedCycle finder = new DirectedCycle(g);
        if (finder.hasCycle()) {
            return SortResult.cyclic(toArray(finder.cycle(), 0));
        }
        DepthFirstOrder dfs = new DepthFirstOrder(g);
        return SortResult.ordered(toArray(dfs.reversePost(), g.V()));
    }

    private static int[] toArray(Iterable<Integer> items, int sizeHint) {
        int n = 0;
        if (sizeHint == 0) {
            for (int ignored : items) {
                n++;
            }
        } else {
            n = sizeHint;
        }
        int[] a = new int[n];
        int i = 0;
        for (int v : items) {
            a[i++] = v;
        }
        return a;
    }
}
