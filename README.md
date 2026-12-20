# University Course Planner — Data Structures Term Project 2026/2027

**Student:** Talha Genç (ID 1008664)
**Project:** 4 — University Course Planner (DFS-based vs. queue-based / Kahn topological sorting)
**GitHub:** https://github.com/talhagencc/ds-course-planner
**Report:** `docs/Technical_Report.pdf` · **UML:** `docs/UML_Diagram.pdf`

A console application that models a curriculum as a directed graph (prerequisite → course) and can:
add/remove courses and prerequisites, show direct prerequisites and dependent courses, produce a valid
course order (Kahn or DFS), detect circular prerequisites and name the courses in the cycle, list the
courses a student may take now, build a semester plan, and show the adjacency list.

## Requirements
* Java 17 or newer (JDK: `javac`, `java`)
* `lib/algs4.jar` (Princeton algs4, included)

## Build
Run all commands from the project folder.

Windows (PowerShell or cmd):
```
javac -cp lib/algs4.jar -d out src/planner/model/*.java src/planner/graph/*.java src/planner/algorithms/*.java src/planner/io/*.java src/planner/app/*.java src/planner/tools/*.java test/planner/*.java
```
Linux / macOS:
```
javac -cp lib/algs4.jar -d out $(find src test -name "*.java")
```
(On Linux/macOS use `:` instead of `;` in the class paths below.)

## Run the application
```
java -cp "lib/algs4.jar;out" planner.app.CoursePlannerApp
java -cp "lib/algs4.jar;out" planner.app.CoursePlannerApp data/curriculum_with_cycle.txt
```
The menu (1–15) covers every function; option 14/15 loads/saves another data file.

## Run the tests
```
java -cp "lib/algs4.jar;out" planner.PlannerTests
```
16 tests (T01–T16), no JUnit needed. Exit code = number of failed tests. Last result: `results/test_results.txt`.

## Benchmarks and experiments
```
java -Xmx3g -cp "lib/algs4.jar;out" planner.tools.Benchmark
java -cp "lib/algs4.jar;out" planner.tools.StackDepthCheck
```
`Benchmark` compares DFS vs. Kahn on random DAGs with V = 1,000 … 512,000 (E = 3V), 3 warm-up + 7 timed runs,
median reported, every result validated. Output: `results/benchmark.csv`, `results/benchmark_cycle.csv`.

## Datasets
| File | Content |
|---|---|
| `data/curriculum.txt` | Simulated 4-year computer-engineering curriculum: 32 courses, 45 prerequisites (not an official curriculum) |
| `data/curriculum_with_cycle.txt` | Same, plus one mistake (CE102 requires CE202) → cycle CE102 → CE201 → CE202 → CE102 |
| generated | `java -cp "lib/algs4.jar;out" planner.tools.CurriculumGenerator 1000 3000 results/random_1000.txt [--cycle] [seed]` |

File format (`#` starts a comment):
```
COURSE;CE201;Data Structures;6
PREREQ;CE201;CE102        # CE102 must be passed before CE201
```

## Package structure
| Package | Content |
|---|---|
| `planner.model` | `Course`, `Curriculum` (editable data, algs4 `ST`/`SET`) |
| `planner.graph` | `CourseGraph` (algs4 `Digraph` + `SeparateChainingHashST` code → index) |
| `planner.algorithms` | `TopologicalSorter`, `DfsTopologicalSorter` (algs4), `KahnTopologicalSorter` (own), `SortResult`, `SemesterPlanner`, `EligibilityChecker`, `OrderValidator` |
| `planner.io` | `CurriculumIO` (load/save) |
| `planner.app` | `CoursePlannerApp` (console menu) |
| `planner.tools` | `CurriculumGenerator`, `Benchmark`, `StackDepthCheck` |
| `test/planner` | `PlannerTests` |

## Sources
All code is my own except the algs4 library (`lib/algs4.jar`, R. Sedgewick & K. Wayne,
https://algs4.cs.princeton.edu), which is used unmodified. Kahn's algorithm follows A. B. Kahn (1962).
Full references: section 11 of the report.
