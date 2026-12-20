package planner.model;

/**
 * One course of the curriculum, e.g. "CE201 Data Structures, 6 ECTS".
 * Immutable value object; the course code is the unique key.
 */
public final class Course implements Comparable<Course> {

    private final String code;
    private final String name;
    private final int credits;

    public Course(String code, String name, int credits) {
        this.code = normalizeCode(code);
        if (this.code.isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be empty.");
        }
        if (!this.code.matches("[A-Z0-9_-]+")) {
            throw new IllegalArgumentException("Course code may only contain letters, digits, '-' and '_': " + code);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Course name cannot be empty.");
        }
        if (credits < 1 || credits > 30) {
            throw new IllegalArgumentException("Credits must be between 1 and 30.");
        }
        this.name = name.trim();
        this.credits = credits;
    }

    /** Codes are compared case-insensitively: "ce201", " CE201 " and "CE201" are the same course. */
    public static String normalizeCode(String code) {
        return code == null ? "" : code.trim().toUpperCase();
    }

    public String code() {
        return code;
    }

    public String name() {
        return name;
    }

    public int credits() {
        return credits;
    }

    @Override
    public int compareTo(Course other) {
        return code.compareTo(other.code);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Course && ((Course) o).code.equals(code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%-7s %-42s %2d ECTS", code, name, credits);
    }
}
