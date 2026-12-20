package planner.io;

import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.Out;
import edu.princeton.cs.algs4.Queue;
import planner.model.Course;
import planner.model.Curriculum;

/**
 * Reads and writes the plain-text curriculum format:
 *
 *   # comment
 *   COURSE;CE201;Data Structures;6        (code; name; ECTS credits)
 *   PREREQ;CE201;CE102                    (course; one of its prerequisites)
 *
 * All COURSE lines are read before the PREREQ lines are applied, so the order of the
 * lines in the file does not matter. Errors name the line number.
 */
public final class CurriculumIO {

    private CurriculumIO() {
    }

    public static Curriculum load(String path) {
        In in;
        try {
            in = new In(path);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Cannot open file: " + path);
        }
        Curriculum curriculum = new Curriculum();
        Queue<String[]> prereqLines = new Queue<>();
        int lineNo = 0;
        while (in.hasNextLine()) {
            String line = in.readLine().trim();
            lineNo++;
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] f = line.split(";");
            try {
                if (f[0].equalsIgnoreCase("COURSE") && f.length == 4) {
                    curriculum.addCourse(new Course(f[1], f[2], Integer.parseInt(f[3].trim())));
                } else if (f[0].equalsIgnoreCase("PREREQ") && f.length == 3) {
                    prereqLines.enqueue(new String[] {f[1], f[2], String.valueOf(lineNo)});
                } else {
                    throw new IllegalArgumentException("expected COURSE;code;name;credits or PREREQ;course;prerequisite");
                }
            } catch (IllegalArgumentException e) {      // includes NumberFormatException
                throw new IllegalArgumentException(path + " line " + lineNo + ": " + e.getMessage());
            }
        }
        for (String[] p : prereqLines) {
            try {
                curriculum.addPrerequisite(p[0], p[1]);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(path + " line " + p[2] + ": " + e.getMessage());
            }
        }
        return curriculum;
    }

    public static void save(Curriculum curriculum, String path) {
        Out out = new Out(path);
        out.println("# Course planner data file: COURSE;code;name;credits and PREREQ;course;prerequisite");
        for (Course c : curriculum.allCourses()) {
            out.println("COURSE;" + c.code() + ";" + c.name() + ";" + c.credits());
        }
        for (Course c : curriculum.allCourses()) {
            for (String pre : curriculum.prerequisitesOf(c.code())) {
                out.println("PREREQ;" + c.code() + ";" + pre);
            }
        }
        out.close();
    }
}
