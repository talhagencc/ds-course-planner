package planner.algorithms;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Queue;

/**
 * Splits the curriculum into semesters (an extension of Kahn's idea, own code).
 *
 * Rules: a course can be placed in a semester only if all its prerequisites were placed
 * in EARLIER semesters, and at most maxPerSemester courses fit in one semester.
 * Available courses wait in a MinPQ (algs4) ordered by vertex index, i.e. alphabetically
 * by course code, so the plan is deterministic (lower course codes first).
 *
 * Time O((V + E) log V) because of the priority queue; space O(V).
 */
public final class SemesterPlanner {

    private SemesterPlanner() {
    }

    /** Returns one queue of vertices per semester. Throws if the graph has a cycle. */
    public static Queue<Queue<Integer>> plan(Digraph g, int maxPerSemester) {
        if (maxPerSemester < 1) {
            throw new IllegalArgumentException("At least one course per semester is needed.");
        }
        int n = g.V();
        int[] indegree = new int[n];
        for (int v = 0; v < n; v++) {
            for (int w : g.adj(v)) {
                indegree[w]++;
            }
        }
        MinPQ<Integer> available = new MinPQ<>();
        for (int v = 0; v < n; v++) {
            if (indegree[v] == 0) {
                available.insert(v);
            }
        }
        Queue<Queue<Integer>> semesters = new Queue<>();
        int placed = 0;
        while (!available.isEmpty()) {
            Queue<Integer> semester = new Queue<>();
            while (!available.isEmpty() && semester.size() < maxPerSemester) {
                semester.enqueue(available.delMin());
            }
            // unlock dependents only AFTER the semester is closed:
            // a course and its prerequisite can never be in the same semester
            Queue<Integer> unlocked = new Queue<>();
            for (int v : semester) {
                placed++;
                for (int w : g.adj(v)) {
                    if (--indegree[w] == 0) {
                        unlocked.enqueue(w);
                    }
                }
            }
            for (int w : unlocked) {
                available.insert(w);
            }
            semesters.enqueue(semester);
        }
        if (placed != n) {
            throw new IllegalStateException("The prerequisites contain a cycle, no plan is possible.");
        }
        return semesters;
    }
}
