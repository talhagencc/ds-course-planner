package planner.algorithms;

/**
 * Result of a topological sort: either a complete order of all vertices,
 * or (if the graph has a directed cycle) the vertices of one cycle.
 * The cycle is given like algs4's DirectedCycle: first vertex = last vertex,
 * consecutive vertices are joined by an edge, e.g. [3, 7, 5, 3].
 */
public final class SortResult {

    private final int[] order;
    private final int[] cycle;

    private SortResult(int[] order, int[] cycle) {
        this.order = order;
        this.cycle = cycle;
    }

    public static SortResult ordered(int[] order) {
        return new SortResult(order, null);
    }

    public static SortResult cyclic(int[] cycle) {
        return new SortResult(null, cycle);
    }

    public boolean hasOrder() {
        return order != null;
    }

    public int[] order() {
        if (order == null) {
            throw new IllegalStateException("The graph has a cycle, there is no order.");
        }
        return order.clone();
    }

    public int[] cycle() {
        if (cycle == null) {
            throw new IllegalStateException("The graph is acyclic.");
        }
        return cycle.clone();
    }
}
