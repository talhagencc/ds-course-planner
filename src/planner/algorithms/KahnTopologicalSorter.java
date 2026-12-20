package planner.algorithms;

import edu.princeton.cs.algs4.Digraph;

/**
 * Approach 2 - queue-based topological sort (Kahn's algorithm).
 *
 * *** INDEPENDENTLY IMPLEMENTED CORE ALGORITHM (own code, not an algs4 class). ***
 * Only the algs4 Digraph is used, as input. The queue, the in-degree bookkeeping and
 * the cycle extraction below are written for this project.
 *
 * Idea: a course whose prerequisites are all taken (in-degree 0) can be taken now.
 *  1. Count the in-degree of every vertex.                              O(V + E)
 *  2. Put every vertex with in-degree 0 into a FIFO queue.              O(V)
 *  3. Repeatedly remove a vertex v from the queue, append it to the order and
 *     "delete" its outgoing edges: decrement the in-degree of each neighbour w;
 *     when it reaches 0, w becomes available and is enqueued.          O(V + E) in total
 *  4. If all V vertices were output, the order is complete. Otherwise the vertices
 *     that never reached in-degree 0 contain a cycle, which is extracted in O(V + E).
 *
 * Time O(V + E), extra space O(V). The algorithm is ITERATIVE (no recursion), so it
 * works on graphs of any depth with the default thread stack.
 */
public class KahnTopologicalSorter implements TopologicalSorter {

    @Override
    public String name() {
        return "Kahn (own, queue-based)";
    }

    @Override
    public SortResult sort(Digraph g) {
        int n = g.V();

        // step 1: in-degrees
        int[] indegree = new int[n];
        for (int v = 0; v < n; v++) {
            for (int w : g.adj(v)) {
                indegree[w]++;
            }
        }

        // step 2: own array-based FIFO queue. Every vertex is enqueued at most once,
        // so an array of size V with a head and a tail index is enough (no resizing).
        int[] queue = new int[n];
        int head = 0;
        int tail = 0;
        for (int v = 0; v < n; v++) {
            if (indegree[v] == 0) {
                queue[tail++] = v;
            }
        }

        // step 3: the dequeue order is the topological order
        while (head < tail) {
            int v = queue[head++];
            for (int w : g.adj(v)) {
                indegree[w]--;
                if (indegree[w] == 0) {
                    queue[tail++] = w;
                }
            }
        }

        if (tail == n) {
            return SortResult.ordered(queue);      // queue[0..n-1] holds the order
        }
        // step 4: some vertices still have indegree > 0 -> there is a cycle
        return SortResult.cyclic(extractCycle(g, indegree));
    }

    /**
     * Every vertex left with indegree &gt; 0 has at least one incoming edge from another
     * vertex that is also left (edges from removed vertices were already subtracted).
     * So from any remaining vertex we can keep walking BACKWARDS along such edges forever;
     * in a finite graph the walk must repeat a vertex, and the part between the two visits
     * is a directed cycle.
     */
    static int[] extractCycle(Digraph g, int[] indegree) {
        int n = g.V();
        int[] pred = new int[n];
        java.util.Arrays.fill(pred, -1);
        for (int v = 0; v < n; v++) {
            if (indegree[v] == 0) {
                continue;
            }
            for (int w : g.adj(v)) {
                if (indegree[w] > 0) {
                    pred[w] = v;                   // v -> w, both still in the remaining part
                }
            }
        }
        int start = 0;
        while (indegree[start] == 0) {
            start++;
        }
        // walk backwards until a vertex repeats; step[v] = when v was visited
        int[] step = new int[n];
        java.util.Arrays.fill(step, -1);
        int[] walk = new int[n + 1];
        int len = 0;
        int x = start;
        while (step[x] == -1) {
            step[x] = len;
            walk[len++] = x;
            x = pred[x];
        }
        // walk[step[x]] .. walk[len-1] is the cycle in reverse edge direction
        int first = step[x];
        int size = len - first;
        int[] cycle = new int[size + 1];
        for (int i = 0; i < size; i++) {
            cycle[i] = walk[len - 1 - i];          // reverse -> forward edge direction
        }
        cycle[size] = cycle[0];
        return cycle;
    }
}
