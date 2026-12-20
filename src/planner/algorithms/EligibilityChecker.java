package planner.algorithms;

import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.SET;
import planner.model.Course;
import planner.model.Curriculum;

/**
 * Which courses may a student take next, given the courses already completed?
 * A course is eligible if it is not completed and ALL its direct prerequisites are completed.
 * Completed courses are kept in an algs4 SET (ordered set, O(log n) contains).
 *
 * Time O(V log V + E log V) for V courses and E prerequisite relationships.
 */
public final class EligibilityChecker {

    private EligibilityChecker() {
    }

    /** Parses "CE101, ce102 MATH101" into a SET of known codes. Unknown codes are an error. */
    public static SET<String> parseCompleted(Curriculum curriculum, String text) {
        SET<String> completed = new SET<>();
        if (text == null || text.trim().isEmpty()) {
            return completed;                      // a new student has completed nothing
        }
        for (String token : text.trim().split("[,;\\s]+")) {
            completed.add(curriculum.require(token).code());
        }
        return completed;
    }

    public static Queue<String> eligibleCourses(Curriculum curriculum, SET<String> completed) {
        Queue<String> result = new Queue<>();
        for (Course c : curriculum.allCourses()) {
            if (completed.contains(c.code())) {
                continue;
            }
            boolean ready = true;
            for (String pre : curriculum.prerequisitesOf(c.code())) {
                if (!completed.contains(pre)) {
                    ready = false;
                    break;
                }
            }
            if (ready) {
                result.enqueue(c.code());
            }
        }
        return result;
    }

    /**
     * Completed courses whose own prerequisites are NOT in the completed list.
     * Not an error (e.g. a transfer student), but worth a warning.
     */
    public static Queue<String> inconsistentCompleted(Curriculum curriculum, SET<String> completed) {
        Queue<String> warnings = new Queue<>();
        for (String code : completed) {
            for (String pre : curriculum.prerequisitesOf(code)) {
                if (!completed.contains(pre)) {
                    warnings.enqueue(code + " (missing " + pre + ")");
                }
            }
        }
        return warnings;
    }
}
