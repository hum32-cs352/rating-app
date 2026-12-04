B08 — Student Assessment Viewer and CSV/TXT Export

Course: Object Oriented Concepts and Programming
Institution: University of Karachi
Section: B
Team: B08

1. Project Overview

The B08 assignment implements a Student Assessment Viewer and report export functionality using Java 17.

The application displays student assessment information and supports exporting assessment overview reports in CSV and TXT formats.

2. Requirements

- JDK 17
- Git
- Windows Command Prompt or PowerShell

Verify Java installation:

java -version
javac -version

3. Repository Setup

Clone the repository:

git clone https://github.com/hum32-cs352/rating-app.git
cd rating-app
git switch team/B08

Run the following commands from the repository root folder.

4. Project Structure

B08 Java source files:

src/pilot/b08/report/

B08 submission and handoff files:

handoff/B08/

The B08 source list is:

handoff/B08/sources.txt

It contains the Java source paths required to compile the project.

5. Baseline Project Runner

The repository's original starter runner is:

run.bat

Run it from the repository root:

run.bat

This is the shared repository baseline runner. It is separate from the B08 report runner.

6. Compile and Run B08

Compile the B08 source list using Java 17 and UTF-8 encoding:

javac --release 17 -encoding UTF-8 -d out/B08 @handoff/B08/sources.txt

Run CSV mode:

java -cp out/B08 pilot.b08.report.Main csv

Run TXT mode:

java -cp out/B08 pilot.b08.report.Main txt

B08 Batch Runner

The B08 batch file is:

handoff\B08\run_report.bat

Run it from the repository root:

handoff\B08\run_report.bat

The batch file changes to the repository root, compiles the B08 source list with Java 17 and UTF-8 encoding, and runs "pilot.b08.report.Main" in its default mode (CSV).

7. Generated Reports

The application generates these report files:

reports/CS352_2026_SemesterII_B_overview.csv
reports/CS352_2026_SemesterII_B_overview.txt

The exported files contain the assessment overview table.

8. Clean Rerun and Overwrite Protection

The report writers protect existing report files from being overwritten.

If the same report file already exists, another run may fail with a "FileAlreadyExistsException".

To perform a clean rerun:

1. Close the application.
2. Move the existing "reports" folder to another location as a backup.
3. Run the compile and execution commands again.
4. Verify the newly generated report files.

The B08 batch runner clears and recreates the "out" build folder. It does not clear the existing "reports" folder.

9. Generated Build Files

- "out/" contains compiled Java class files.
- "reports/" contains generated CSV and TXT reports.

These folders are generated during compilation and execution.

10. UML Diagram

The B08 UML diagram is provided in two formats:

- "uml.drawio" — editable UML diagram.
- "uml.png" — image version.

"B08 UML Diagram" (uml.png)

11. Team Contributions and Test Results

The handoff folder contains the following submission records:

- "Assignment responsibilities.pdf" — assignment responsibilities and instructions.
- "contributions.txt" — team member contributions.
- "test-results.txt" — compilation, execution, and independent testing results.

Test results must reflect the actual outcome of each test. Failed tests and their subsequent retests should be recorded separately.
