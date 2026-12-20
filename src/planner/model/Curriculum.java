package planner.model;

import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.ST;
import edu.princeton.cs.algs4.SET;
import planner.graph.CourseGraph;

/**
 * The editable list of courses and prerequisite relationships.
 *
 * Data structures (algs4):
 *  - ST&lt;String, Course&gt;        courses by code, ordered (red-black BST) so listings are alphabetical.
 *  - ST&lt;String, SET&lt;String&gt;&gt;  for every course the SET of its direct prerequisites.
 *
 * algs4 Digraph has no removeEdge/removeVertex, so the curriculum keeps this editable
 * "source of truth" and builds a fresh Digraph (see {@link #buildGraph()}) whenever an
 * algorithm has to run. Building costs O(V + E), the same as the algorithms themselves.
 */
public class Curriculum {

    private final ST<String, Course> courses = new ST<>();
    private final ST<String, SET<String>> prerequisites = new ST<>();
    private int prerequisiteCount = 0;

    // ------------------------------------------------------------------ courses

    public void addCourse(Course course) {
        if (courses.contains(course.code())) {
            throw new IllegalArgumentException("Course " + course.code() + " already exists.");
        }
        courses.put(course.code(), course);
        prerequisites.put(course.code(), new SET<>());
    }

    /** Removes the course and every prerequisite relationship it takes part in. O(V log V). */
    public Course removeCourse(String code) {
        Course course = require(code);
        prerequisiteCount -= prerequisites.get(course.code()).size();
        prerequisites.delete(course.code());
        courses.delete(course.code());
        for (String other : prerequisites.keys()) {
            SET<String> pre = prerequisites.get(other);
            if (pre.contains(course.code())) {
                pre.delete(course.code());
                prerequisiteCount--;
            }
        }
        return course;
    }

    public boolean contains(String code) {
        return courses.contains(Course.normalizeCode(code));
    }

    /** Returns the course or throws a clear message for unknown codes (input validation). */
    public Course require(String code) {
        Course c = courses.get(Course.normalizeCode(code));
        if (c == null) {
            throw new IllegalArgumentException("Unknown course code: " + Course.normalizeCode(code));
        }
        return c;
    }

    public Iterable<Course> allCourses() {
        Queue<Course> q = new Queue<>();
        for (String code : courses.keys()) {
            q.enqueue(courses.get(code));
        }
        return q;
    }

    public int courseCount() {
        return courses.size();
    }

    public int prerequisiteCount() {
        return prerequisiteCount;
    }

    // ------------------------------------------------------------------ prerequisites

    /**
     * Records "prerequisite must be passed before course".
     * Rejects unknown codes, self-loops and duplicates. Cycles are allowed here on purpose:
     * real data can contain mistakes, and detecting them is one of the program's features.
     */
    public void addPrerequisite(String courseCode, String prerequisiteCode) {
        Course course = require(courseCode);
        Course pre = require(prerequisiteCode);
        if (course.equals(pre)) {
            throw new IllegalArgumentException("A course cannot be its own prerequisite: " + course.code());
        }
        SET<String> set = prerequisites.get(course.code());
        if (set.contains(pre.code())) {
            throw new IllegalArgumentException(pre.code() + " is already a prerequisite of " + course.code() + ".");
        }
        set.add(pre.code());
        prerequisiteCount++;
    }

    public void removePrerequisite(String courseCode, String prerequisiteCode) {
        Course course = require(courseCode);
        Course pre = require(prerequisiteCode);
        SET<String> set = prerequisites.get(course.code());
        if (!set.contains(pre.code())) {
            throw new IllegalArgumentException(pre.code() + " is not a prerequisite of " + course.code() + ".");
        }
        set.delete(pre.code());
        prerequisiteCount--;
    }

    /** Direct prerequisites of a course, in alphabetical order. O(log V). */
    public Iterable<String> prerequisitesOf(String code) {
        return prerequisites.get(require(code).code());
    }

    /** Courses that list the given course as a direct prerequisite. O(V log V). */
    public Iterable<String> dependentsOf(String code) {
        String c = require(code).code();
        Queue<String> result = new Queue<>();
        for (String other : prerequisites.keys()) {
            if (prerequisites.get(other).contains(c)) {
                result.enqueue(other);
            }
        }
        return result;
    }

    // ------------------------------------------------------------------ graph

    /**
     * Builds the Digraph used by the algorithms. Vertices are numbered in alphabetical
     * order of the course codes; an edge p -> c means "p is a prerequisite of c",
     * so every topological order lists prerequisites before the courses that need them.
     */
    public CourseGraph buildGraph() {
        String[] codes = new String[courses.size()];
        int i = 0;
        for (String code : courses.keys()) {
            codes[i++] = code;
        }
        CourseGraph graph = new CourseGraph(codes);
        for (String course : prerequisites.keys()) {
            for (String pre : prerequisites.get(course)) {
                graph.addPrerequisite(course, pre);
            }
        }
        return graph;
    }
}
