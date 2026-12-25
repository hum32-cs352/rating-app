Markdown
# Team B03 Handoff (`src/collection`)

This handoff covers the consolidated `collection` package and supporting artifacts for **Team B03** on the `team/B03` branch.

## Core Classes (`src/collection/`)
- `Course`  Represents course metadata and section details.
- `Register`  Manages registered students, seat-number lookups, name searches, defensive copies (`getAll()`, `getStudents()`), and iteration (`Iterable<Student>`).
- `AttendanceRecord`  Tracks lecture attendance marks (`0`/`1`/unmarked), calculates attendance percentages, and determines eligibility status (`INCOMPLETE`, `NOT_ELIGIBLE`, `FORM_AND_FEE_REQUIRED`, `ELIGIBLE`).
- `AttendanceReader`  Imports student rosters from Excel workbooks (`.xls`/`.xlsx`), validates entries, and exports multi-sheet attendance reports using Apache POI.
- `RegisterDemo` & `AttendanceReaderDemo` Exercise register snapshots, roster integration, attendance calculations, and report generation.

## Requirements
- **Java 17** (`javac --release 17`)
- **Apache POI (`5.2.5`)** JARs placed in `handoff/B03/lib/` (via `handoff/B03/setup_poi.bat`)

## Handoff Files (`handoff/B03/`)
- `README.md` High-level overview of the B03 `collection` module.
- `guide.md`  Step-by-step build, execution, and handoff instructions.
- `contributions.txt`  Summary of team contributions.
- `results.txt`  Test and demo execution output.
- `sources.txt`  Java source file list passed to `javac @handoff\B03\sources.txt`.
- `run_demo.bat`  Compiles the project with Java 17 and runs the B03 demos.
- `setup_poi.bat` Prepares Apache POI `5.2.5` dependencies in `handoff/B03/lib/`.