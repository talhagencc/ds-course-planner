package planner.algorithms;

import edu.princeton.cs.algs4.Digraph;

/**
 * Common interface of the two compared approaches, so the menu, the tests and the
 * benchmark can run either one through the same code (strategy pattern).
 */
public interface TopologicalSorter {

    /** Short name used in menus and benchmark tables. */
    String name();

    /** Returns a topological order of g, or one directed cycle if no order exists. */
    SortResult sort(Digraph g);
}
