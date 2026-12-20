package planner;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.SET;
import planner.algorithms.DfsTopologicalSorter;
import planner.algorithms.EligibilityChecker;
import planner.algorithms.KahnTopologicalSorter;
import planner.algorithms.OrderValidator;
import planner.algorithms.SemesterPlanner;
import planner.algorithms.SortResult;
import planner.algorithms.TopologicalSorter;
import planner.graph.CourseGraph;
import planner.io.CurriculumIO;
import planner.model.Course;
import planner.model.Curriculum;
import planner.tools.CurriculumGenerator;

/**
 * Self-contained test suite (no JUnit needed, only algs4.jar).
 * Every test prints PASS or FAIL with the reason; the exit code is the number of failures.
 *
 * Run (from the project folder, Windows):
 *   javac -cp lib/algs4.jar -d out src/planner/*&#47;*.java test/planner/PlannerTests.java
 *   java  -cp "lib/algs4.jar;out" planner.PlannerTests
 */
public final class PlannerTests {

    private static int passed = 0;
    private static int failed = 0;
    private static final TopologicalSorter[] SORTERS = {new DfsTopologicalSorter(), new KahnTopologicalSorter()};

    public static void main(String[] args) {
        java.util.Locale.setDefault(java.util.Locale.US);
        test("T01 sample curriculum loads with 32 courses / 45 prerequisites", PlannerTests::loadSample);
        test("T02 both algorithms give a valid order of the sample curriculum", PlannerTests::validOrderSample);
        test("T03 a prerequisite always comes before its course (CE101 < CE102 < CE201 < CE202)", PlannerTests::chainOrder);
        test("T04 cycle in data file is detected and reported by both algorithms", PlannerTests::cycleFile);
        test("T05 self-prerequisite is rejected", PlannerTests::selfLoop);
        test("T06 duplicate prerequisite and duplicate course are rejected", PlannerTests::duplicates);
        test("T07 unknown course codes are rejected with a clear message", PlannerTests::unknownCodes);
        test("T08 empty curriculum: empty order, no crash", PlannerTests::emptyGraph);
        test("T09 disconnected courses (no prerequisites at all) are all ordered", PlannerTests::disconnected);
        test("T10 eligibility: new student / after year 1 / with unknown code", PlannerTests::eligibility);
        test("T11 removing a course also removes its prerequisite edges", PlannerTests::removeCourse);
        test("T12 semester plan respects prerequisites and the per-semester limit", PlannerTests::semesterPlan);
        test("T13 save + load gives the same curriculum", PlannerTests::saveLoad);
        test("T14 random DAGs (V = 10 .. 50 000): both orders valid", PlannerTests::randomDags);
        test("T15 random graphs with an added cycle: both report a real cycle", PlannerTests::randomCycles);
        test("T16 single course depending on itself in a raw Digraph (self-loop)", PlannerTests::rawSelfLoop);

        System.out.printf("%n%d passed, %d failed%n", passed, failed);
        System.exit(failed);
    }

    // ------------------------------------------------------------------ tests

    private static void loadSample() {
        Curriculum c = CurriculumIO.load("data/curriculum.txt");
        check(c.courseCount() == 32, "courses = " + c.courseCount());
        check(c.prerequisiteCount() == 45, "prerequisites = " + c.prerequisiteCount());
    }

    private static void validOrderSample() {
        CourseGraph g = CurriculumIO.load("data/curriculum.txt").buildGraph();
        for (TopologicalSorter s : SORTERS) {
            SortResult r = s.sort(g.digraph());
            check(r.hasOrder(), s.name() + " found no order");
            check(OrderValidator.isTopologicalOrder(g.digraph(), r.order()), s.name() + " order invalid");
        }
    }

    private static void chainOrder() {
        CourseGraph g = CurriculumIO.load("data/curriculum.txt").buildGraph();
        String[] chain = {"CE101", "CE102", "CE201", "CE202", "CE303", "CE403"};
        for (TopologicalSorter s : SORTERS) {
            int[] pos = positions(s.sort(g.digraph()).order());
            for (int i = 0; i + 1 < chain.length; i++) {
                check(pos[g.index(chain[i])] < pos[g.index(chain[i + 1])],
                        s.name() + ": " + chain[i] + " not before " + chain[i + 1]);
            }
        }
    }

    private static void cycleFile() {
        CourseGraph g = CurriculumIO.load("data/curriculum_with_cycle.txt").buildGraph();
        for (TopologicalSorter s : SORTERS) {
            SortResult r = s.sort(g.digraph());
            check(!r.hasOrder(), s.name() + " missed the cycle");
            int[] cycle = r.cycle();
            check(OrderValidator.isCycle(g.digraph(), cycle), s.name() + " returned a non-cycle");
            SET<String> names = new SET<>();
            for (int v : cycle) {
                names.add(g.code(v));
            }
            check(names.contains("CE102") && names.contains("CE201") && names.contains("CE202") && names.size() == 3,
                    s.name() + " cycle should be CE102, CE201, CE202 but was " + names);
        }
    }

    private static void selfLoop() {
        Curriculum c = small();
        expectError(() -> c.addPrerequisite("A1", "A1"), "own prerequisite");
    }

    private static void duplicates() {
        Curriculum c = small();
        c.addPrerequisite("B1", "A1");
        expectError(() -> c.addPrerequisite("b1", " a1 "), "already a prerequisite");
        expectError(() -> c.addCourse(new Course("a1", "Other", 5)), "already exists");
    }

    private static void unknownCodes() {
        Curriculum c = small();
        expectError(() -> c.addPrerequisite("A1", "XYZ999"), "Unknown course code: XYZ999");
        expectError(() -> c.prerequisitesOf("NOPE"), "Unknown course code");
        expectError(() -> c.removeCourse("NOPE"), "Unknown course code");
        expectError(() -> CurriculumIO.load("data/does_not_exist.txt"), "Cannot open");
        expectError(() -> new Course("A 1", "Bad code", 5), "may only contain");
        expectError(() -> new Course("A2", "Bad credits", 0), "Credits");
    }

    private static void emptyGraph() {
        CourseGraph g = new Curriculum().buildGraph();
        for (TopologicalSorter s : SORTERS) {
            SortResult r = s.sort(g.digraph());
            check(r.hasOrder() && r.order().length == 0, s.name() + " on empty graph");
        }
    }

    private static void disconnected() {
        Curriculum c = new Curriculum();
        for (int i = 0; i < 6; i++) {
            c.addCourse(new Course("X" + i, "Independent " + i, 5));
        }
        CourseGraph g = c.buildGraph();
        for (TopologicalSorter s : SORTERS) {
            SortResult r = s.sort(g.digraph());
            check(r.hasOrder() && OrderValidator.isTopologicalOrder(g.digraph(), r.order()), s.name());
        }
        check(SemesterPlanner.plan(g.digraph(), 4).size() == 2, "6 free courses with max 4 -> 2 semesters");
    }

    private static void eligibility() {
        Curriculum c = CurriculumIO.load("data/curriculum.txt");
        Queue<String> first = EligibilityChecker.eligibleCourses(c, new SET<>());
        check(first.size() == 5, "new student should have 5 options, got " + first.size());   // CE101 ENG101 MATH101 MATH111 PHYS101
        SET<String> year1 = EligibilityChecker.parseCompleted(c,
                "ce101, CE102 MATH101 MATH102;MATH111 PHYS101 PHYS102 ENG101 ENG102");
        SET<String> eligible = toSet(EligibilityChecker.eligibleCourses(c, year1));
        check(eligible.contains("CE201") && eligible.contains("CE203") && eligible.contains("MATH201")
                && eligible.contains("MATH202"), "year-2 courses missing: " + eligible);
        check(!eligible.contains("CE306"), "CE306 also needs MATH201");
        check(!eligible.contains("CE202"), "CE202 needs CE201 first");
        check(!eligible.contains("CE101"), "completed courses must not be offered again");
        expectError(() -> EligibilityChecker.parseCompleted(c, "CE101 FOO1"), "Unknown course code: FOO1");
        SET<String> odd = EligibilityChecker.parseCompleted(c, "CE202");
        check(EligibilityChecker.inconsistentCompleted(c, odd).size() == 2, "CE202 without CE201/MATH111 -> 2 warnings");
    }

    private static void removeCourse() {
        Curriculum c = CurriculumIO.load("data/curriculum.txt");
        c.removeCourse("CE201");      // CE201 had 2 prerequisites and is needed by CE202, CE205, CE301, CE305
        check(c.courseCount() == 31, "courses after removal");
        check(c.prerequisiteCount() == 45 - 2 - 4, "prerequisites after removal = " + c.prerequisiteCount());
        check(!c.dependentsOf("CE102").iterator().hasNext() || !toSet(c.dependentsOf("CE102")).contains("CE201"),
                "CE201 still listed");
        CourseGraph g = c.buildGraph();
        check(OrderValidator.isTopologicalOrder(g.digraph(), new KahnTopologicalSorter().sort(g.digraph()).order()),
                "order after removal");
    }

    private static void semesterPlan() {
        CourseGraph g = CurriculumIO.load("data/curriculum.txt").buildGraph();
        Queue<Queue<Integer>> plan = SemesterPlanner.plan(g.digraph(), 5);
        int[] semesterOf = new int[g.V()];
        int s = 0;
        int total = 0;
        for (Queue<Integer> sem : plan) {
            check(sem.size() <= 5, "semester " + s + " has " + sem.size() + " courses");
            for (int v : sem) {
                semesterOf[v] = s;
                total++;
            }
            s++;
        }
        check(total == 32, "all courses planned");
        for (int v = 0; v < g.V(); v++) {
            for (int w : g.digraph().adj(v)) {
                check(semesterOf[v] < semesterOf[w], g.code(v) + " must be in an earlier semester than " + g.code(w));
            }
        }
        expectError(() -> SemesterPlanner.plan(CurriculumIO.load("data/curriculum_with_cycle.txt").buildGraph().digraph(), 5),
                "cycle");
    }

    private static void saveLoad() {
        Curriculum c = CurriculumIO.load("data/curriculum.txt");
        String tmp = "results/roundtrip_test.txt";
        CurriculumIO.save(c, tmp);
        Curriculum d = CurriculumIO.load(tmp);
        check(d.courseCount() == c.courseCount() && d.prerequisiteCount() == c.prerequisiteCount(), "counts differ");
        check(toSet(d.prerequisitesOf("CE402")).size() == 3, "CE402 prerequisites");
        new java.io.File(tmp).delete();
    }

    private static void randomDags() {
        int[] sizes = {10, 100, 1000, 10_000, 50_000};
        for (int V : sizes) {
            Digraph g = CurriculumGenerator.randomDag(V, (int) Math.min(3L * V, (long) V * (V - 1) / 2), V);
            for (TopologicalSorter s : SORTERS) {
                SortResult r = s.sort(g);
                check(r.hasOrder() && OrderValidator.isTopologicalOrder(g, r.order()), s.name() + " V=" + V);
            }
        }
    }

    private static void randomCycles() {
        for (int V : new int[] {5, 50, 500, 5000}) {
            Digraph g = CurriculumGenerator.withCycle(CurriculumGenerator.randomDag(V, 2 * V, V + 1), V);
            for (TopologicalSorter s : SORTERS) {
                SortResult r = s.sort(g);
                check(!r.hasOrder() && OrderValidator.isCycle(g, r.cycle()), s.name() + " V=" + V);
            }
        }
    }

    private static void rawSelfLoop() {
        Digraph g = new Digraph(3);
        g.addEdge(0, 1);
        g.addEdge(2, 2);
        for (TopologicalSorter s : SORTERS) {
            SortResult r = s.sort(g);
            check(!r.hasOrder() && OrderValidator.isCycle(g, r.cycle()), s.name());
        }
    }

    // ------------------------------------------------------------------ helpers

    private static Curriculum small() {
        Curriculum c = new Curriculum();
        c.addCourse(new Course("A1", "Course A", 5));
        c.addCourse(new Course("B1", "Course B", 5));
        return c;
    }

    private static int[] positions(int[] order) {
        int[] pos = new int[order.length];
        for (int i = 0; i < order.length; i++) {
            pos[order[i]] = i;
        }
        return pos;
    }

    private static SET<String> toSet(Iterable<String> items) {
        SET<String> s = new SET<>();
        for (String x : items) {
            s.add(x);
        }
        return s;
    }

    private static final class Failure extends RuntimeException {
        private static final long serialVersionUID = 1L;

        Failure(String m) {
            super(m);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new Failure(message);
        }
    }

    private static void expectError(Runnable action, String expectedText) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            check(e.getMessage() != null && e.getMessage().contains(expectedText),
                    "wrong message: \"" + e.getMessage() + "\" (expected to contain \"" + expectedText + "\")");
            return;
        }
        throw new Failure("expected an error containing \"" + expectedText + "\"");
    }

    private static void test(String name, Runnable body) {
        long t0 = System.nanoTime();
        try {
            body.run();
            passed++;
            System.out.printf("PASS  %-80s %7.1f ms%n", name, (System.nanoTime() - t0) / 1e6);
        } catch (RuntimeException e) {             // includes Failure
            failed++;
            System.out.printf("FAIL  %-80s -> %s%n", name, e);
        }
    }
}
