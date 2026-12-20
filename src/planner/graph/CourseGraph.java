package planner.graph;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.SeparateChainingHashST;

/**
 * A read-only snapshot of the curriculum as an algs4 {@link Digraph}.
 *
 *  - Digraph: vertices are courses, edge p -> c means "p is a prerequisite of c".
 *  - SeparateChainingHashST&lt;String, Integer&gt; (the algs4 hash symbol table):
 *    course code -> vertex index in O(1) average time.
 *  - String[] codes: vertex index -> course code in O(1).
 *
 * The same index/name idea as algs4's SymbolDigraph, but built from the curriculum
 * instead of from a file.
 */
public class CourseGraph {

    private final Digraph digraph;
    private final SeparateChainingHashST<String, Integer> indexOf = new SeparateChainingHashST<>();
    private final String[] codes;

    public CourseGraph(String[] codes) {
        this.codes = codes.clone();
        for (int v = 0; v < codes.length; v++) {
            indexOf.put(codes[v], v);
        }
        this.digraph = new Digraph(codes.length);
    }

    /** Wraps an existing digraph (used by the benchmark and generator). Codes are V0, V1, ... */
    public static CourseGraph ofDigraph(Digraph g) {
        String[] names = new String[g.V()];
        for (int v = 0; v < names.length; v++) {
            names[v] = "V" + v;
        }
        CourseGraph cg = new CourseGraph(names);
        for (int v = 0; v < g.V(); v++) {
            for (int w : g.adj(v)) {
                cg.digraph.addEdge(v, w);
            }
        }
        return cg;
    }

    void addEdge(int from, int to) {
        digraph.addEdge(from, to);
    }

    /** Adds the edge prerequisite -> course. */
    public void addPrerequisite(String course, String prerequisite) {
        digraph.addEdge(index(prerequisite), index(course));
    }

    public int index(String code) {
        Integer v = indexOf.get(code);
        if (v == null) {
            throw new IllegalArgumentException("Unknown course code: " + code);
        }
        return v;
    }

    public String code(int v) {
        return codes[v];
    }

    public Digraph digraph() {
        return digraph;
    }

    public int V() {
        return digraph.V();
    }

    public int E() {
        return digraph.E();
    }
}
