package planner.app;

import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.SET;
import planner.algorithms.DfsTopologicalSorter;
import planner.algorithms.EligibilityChecker;
import planner.algorithms.KahnTopologicalSorter;
import planner.algorithms.SemesterPlanner;
import planner.algorithms.SortResult;
import planner.algorithms.TopologicalSorter;
import planner.graph.CourseGraph;
import planner.io.CurriculumIO;
import planner.model.Course;
import planner.model.Curriculum;

import java.util.Scanner;

/**
 * Menu-driven console application. It only reads input, calls the model/algorithm
 * classes and prints the results; invalid input is reported, never fatal.
 *
 * Run:  java -cp "lib/algs4.jar;out" planner.app.CoursePlannerApp [dataFile]
 *       (default data file: data/curriculum.txt; on Linux/macOS use ':' instead of ';')
 */
public class CoursePlannerApp {

    private static final String DEFAULT_FILE = "data/curriculum.txt";

    private final Scanner in;
    private Curriculum curriculum;
    private final TopologicalSorter dfs = new DfsTopologicalSorter();
    private final TopologicalSorter kahn = new KahnTopologicalSorter();

    public CoursePlannerApp(Curriculum curriculum, Scanner in) {
        this.curriculum = curriculum;
        this.in = in;
    }

    public static void main(String[] args) {
        java.util.Locale.setDefault(java.util.Locale.US);
        String file = args.length > 0 ? args[0] : DEFAULT_FILE;
        Curriculum c;
        try {
            c = CurriculumIO.load(file);
            System.out.printf("Loaded %s: %d courses, %d prerequisite relationships.%n",
                    file, c.courseCount(), c.prerequisiteCount());
        } catch (IllegalArgumentException e) {
            System.out.println("Could not load " + file + " (" + e.getMessage() + "). Starting with an empty curriculum.");
            c = new Curriculum();
        }
        new CoursePlannerApp(c, new Scanner(System.in)).run();
    }

    public void run() {
        while (true) {
            printMenu();
            String choice = readLine("Choose: ");
            try {
                switch (choice) {
                    case "1": listCourses(); break;
                    case "2": addCourse(); break;
                    case "3": removeCourse(); break;
                    case "4": addPrerequisite(); break;
                    case "5": removePrerequisite(); break;
                    case "6": showPrerequisites(); break;
                    case "7": showDependents(); break;
                    case "8": courseOrder(); break;
                    case "9": detectCycle(); break;
                    case "10": eligibility(); break;
                    case "11": semesterPlan(); break;
                    case "12": showDependencies(); break;
                    case "13": compareAlgorithms(); break;
                    case "14": load(); break;
                    case "15": save(); break;
                    case "0":
                        System.out.println("Goodbye.");
                        return;
                    default:
                        System.out.println("Unknown option.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.printf("=== Course Planner (%d courses, %d prerequisites) ===%n",
                curriculum.courseCount(), curriculum.prerequisiteCount());
        System.out.println(" 1) List courses               2) Add course               3) Remove course");
        System.out.println(" 4) Add prerequisite           5) Remove prerequisite");
        System.out.println(" 6) Direct prerequisites of a course   7) Courses that require a course");
        System.out.println(" 8) Valid course order         9) Detect circular prerequisites");
        System.out.println("10) Eligibility check         11) Semester plan          12) Dependency list (adjacency)");
        System.out.println("13) Compare DFS vs Kahn       14) Load file              15) Save file");
        System.out.println(" 0) Exit");
    }

    // ------------------------------------------------------------------ editing

    private void listCourses() {
        if (curriculum.courseCount() == 0) {
            System.out.println("No courses.");
        }
        for (Course c : curriculum.allCourses()) {
            System.out.println(c);
        }
    }

    private void addCourse() {
        String code = readLine("Code (e.g. CE210): ");
        String name = readLine("Name: ");
        int credits = readInt("ECTS credits (1-30): ");
        Course c = new Course(code, name, credits);
        curriculum.addCourse(c);
        System.out.println("Added: " + c);
    }

    private void removeCourse() {
        Course c = curriculum.removeCourse(readLine("Code: "));
        System.out.println("Removed " + c.code() + " and all its prerequisite relationships.");
    }

    private void addPrerequisite() {
        String course = readLine("Course: ");
        String pre = readLine("Prerequisite of " + Course.normalizeCode(course) + ": ");
        curriculum.addPrerequisite(course, pre);
        System.out.println("Added: " + Course.normalizeCode(pre) + " -> " + Course.normalizeCode(course));
        SortResult r = kahn.sort(curriculum.buildGraph().digraph());
        if (!r.hasOrder()) {
            System.out.println("Warning: this creates circular prerequisites (see option 9).");
        }
    }

    private void removePrerequisite() {
        String course = readLine("Course: ");
        String pre = readLine("Prerequisite to remove: ");
        curriculum.removePrerequisite(course, pre);
        System.out.println("Removed.");
    }

    // ------------------------------------------------------------------ queries

    private void showPrerequisites() {
        Course c = curriculum.require(readLine("Course: "));
        System.out.println("Direct prerequisites of " + c.code() + " " + c.name() + ":");
        printCodes(curriculum.prerequisitesOf(c.code()), "  (none - can be taken in the first semester)");
    }

    private void showDependents() {
        Course c = curriculum.require(readLine("Course: "));
        System.out.println("Courses that directly require " + c.code() + ":");
        printCodes(curriculum.dependentsOf(c.code()), "  (none)");
    }

    private void courseOrder() {
        String a = readLine("Algorithm: 1) Kahn (queue)  2) DFS (reverse postorder) [1]: ");
        TopologicalSorter sorter = a.equals("2") ? dfs : kahn;
        CourseGraph g = curriculum.buildGraph();
        SortResult r = sorter.sort(g.digraph());
        if (!r.hasOrder()) {
            printCycle(g, r.cycle());
            return;
        }
        System.out.println("A valid order (" + sorter.name() + "):");
        int[] order = r.order();
        for (int i = 0; i < order.length; i++) {
            Course c = curriculum.require(g.code(order[i]));
            System.out.printf("%3d. %s%n", i + 1, c);
        }
    }

    private void detectCycle() {
        CourseGraph g = curriculum.buildGraph();
        SortResult byDfs = dfs.sort(g.digraph());
        SortResult byKahn = kahn.sort(g.digraph());
        if (byDfs.hasOrder() && byKahn.hasOrder()) {
            System.out.println("No circular prerequisites. Both algorithms found a valid order.");
            return;
        }
        System.out.println("DFS (algs4 DirectedCycle) found:");
        printCycle(g, byDfs.cycle());
        System.out.println("Kahn (remaining in-degree > 0) found:");
        printCycle(g, byKahn.cycle());
    }

    private void eligibility() {
        String text = readLine("Completed courses (separated by commas or spaces, empty = none): ");
        SET<String> completed = EligibilityChecker.parseCompleted(curriculum, text);
        Queue<String> warn = EligibilityChecker.inconsistentCompleted(curriculum, completed);
        if (!warn.isEmpty()) {
            System.out.println("Note: completed without a listed prerequisite: " + join(warn));
        }
        Queue<String> eligible = EligibilityChecker.eligibleCourses(curriculum, completed);
        System.out.println("You can take now (" + eligible.size() + "):");
        for (String code : eligible) {
            System.out.println("  " + curriculum.require(code));
        }
    }

    private void semesterPlan() {
        int max = readInt("Maximum courses per semester (e.g. 5): ");
        CourseGraph g = curriculum.buildGraph();
        Queue<Queue<Integer>> plan = SemesterPlanner.plan(g.digraph(), max);
        int s = 1;
        for (Queue<Integer> semester : plan) {
            int ects = 0;
            StringBuilder sb = new StringBuilder();
            for (int v : semester) {
                ects += curriculum.require(g.code(v)).credits();
                sb.append(g.code(v)).append(' ');
            }
            System.out.printf("Semester %2d (%2d ECTS): %s%n", s++, ects, sb.toString().trim());
        }
    }

    /** Adjacency list: for every course, the courses it unlocks (outgoing edges). */
    private void showDependencies() {
        CourseGraph g = curriculum.buildGraph();
        System.out.println("prerequisite -> courses that need it   (" + g.V() + " vertices, " + g.E() + " edges)");
        for (int v = 0; v < g.V(); v++) {
            StringBuilder sb = new StringBuilder();
            for (int w : g.digraph().adj(v)) {
                sb.append(g.code(w)).append(' ');
            }
            System.out.printf("%-8s -> %s%n", g.code(v), sb.length() == 0 ? "-" : sb.toString().trim());
        }
    }

    private void compareAlgorithms() {
        CourseGraph g = curriculum.buildGraph();
        TopologicalSorter[] sorters = {dfs, kahn};
        String[] lines = new String[2];
        for (int s = 0; s < 2; s++) {
            long t0 = System.nanoTime();
            SortResult r = sorters[s].sort(g.digraph());
            double ms = (System.nanoTime() - t0) / 1e6;
            StringBuilder sb = new StringBuilder();
            if (r.hasOrder()) {
                for (int v : r.order()) {
                    sb.append(g.code(v)).append(' ');
                }
            } else {
                sb.append("CYCLE: ");
                for (int v : r.cycle()) {
                    sb.append(g.code(v)).append(' ');
                }
            }
            lines[s] = String.format("%-28s %8.3f ms%n  %s", sorters[s].name(), ms, sb.toString().trim());
        }
        System.out.println(lines[0]);
        System.out.println(lines[1]);
        System.out.println("Both orders are valid but usually different: DFS finishes deep chains first,");
        System.out.println("Kahn takes the courses level by level (all courses without prerequisites first).");
        System.out.println("For timings on large graphs run planner.tools.Benchmark.");
    }

    private void load() {
        String file = readLine("File [" + DEFAULT_FILE + "]: ");
        Curriculum loaded = CurriculumIO.load(file.isEmpty() ? DEFAULT_FILE : file);
        curriculum = loaded;
        System.out.printf("Loaded %d courses, %d prerequisites.%n", loaded.courseCount(), loaded.prerequisiteCount());
    }

    private void save() {
        String file = readLine("File: ");
        if (file.isEmpty()) {
            throw new IllegalArgumentException("A file name is required.");
        }
        CurriculumIO.save(curriculum, file);
        System.out.println("Saved to " + file);
    }

    // ------------------------------------------------------------------ helpers

    private void printCycle(CourseGraph g, int[] cycle) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cycle.length; i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(g.code(cycle[i]));
        }
        System.out.println("  No valid order exists. Circular prerequisites: " + sb);
        System.out.println("  (A -> B means A must be passed before B.)");
    }

    private static void printCodes(Iterable<String> codes, String ifEmpty) {
        boolean any = false;
        for (String code : codes) {
            System.out.println("  " + code);
            any = true;
        }
        if (!any) {
            System.out.println(ifEmpty);
        }
    }

    private static String join(Iterable<String> items) {
        StringBuilder sb = new StringBuilder();
        for (String s : items) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(s);
        }
        return sb.toString();
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            System.out.println();
            System.exit(0);
        }
        return in.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}
