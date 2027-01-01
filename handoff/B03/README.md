# B03 Register and Attendance (`src/collection`)

Team B03 wrote the original `collection` package (PR #14). Team B02 reviewed it, repaired it and extended it
(issue #17). This handoff describes the finished module. The UML diagram below shows the real classes.

![B03 UML class diagram](B03-uml.png)

Source of the diagram: `B03_uml.drawio` (open it at diagrams.net).

## Classes (`src/collection/`)
- `Course` - course code, title and outline file. Rejects null or blank values.
- `Register` - the students of one class. `add`, `findBySeatNo`, `update`, `removeBySeatNo`, `searchByName`,
  and defensive copies with `getAll()` and `getStudents()`. It is `Iterable<Student>`.
  `update()` and `removeBySeatNo()` return `true` when a student was changed and `false` when the seat is not found.
- `AttendanceRecord` - lecture marks (`1` present, `0` absent, unmarked), total, percentage and status:
  `INCOMPLETE`, `NOT_ELIGIBLE`, `FORM_AND_FEE_REQUIRED` (60% up to 75%), `ELIGIBLE` (75% or more).
- `AttendanceReader` - `read(File, String, SectionName)` reads seat numbers (column C) and names (column D) from
  Excel row 8 of one sheet. The sheet name is not trimmed because one office sheet is called `"BSCS "`.
- `RegisterDemo` - tests Register, Course and AttendanceRecord.
- `AttendanceReaderDemo` - tests the reader and the attendance rules, then writes one `.xlsx` with three sheets
  (`Y2_A`, `Y3_B`, `Y4_A`) to `out\b03\demo_attendance.xlsx`.
- `RosterReloadDemo` - sorts a synthetic roster by seat number, saves and loads it with B09's
  `CsvStudentRepository`, and fills a new `Register`.

Reused from other modules: A02 `Student`, `Section`, `SectionName` and B09 `StudentRepository`, `CsvStudentRepository`.

## How to run (Windows, JDK 17)
1. Check `java -version` and `javac -version` show 17.
2. From the project folder run `handoff\B03\run_demo.bat`. The first run calls `setup_poi.bat`, which downloads
   Apache POI 5.2.5 into `handoff\B03\lib\` (internet needed once).
3. The runner removes and recreates only `out\b03\`, compiles with `javac --release 17`, and runs
   `RegisterDemo`, `AttendanceReaderDemo` and `RosterReloadDemo`.
4. Success ends with `ALL B03 DEMOS PASSED`.

Office files: the three original office attendance files are private and must never be placed in rating-app/ or committed to the repository. Store them in an external folder and run handoff\B03\run_demo.bat office "C:\path\to\rosters". OfficeCounts uses AttendanceReader to read First Year, Semester II, Sections A, B, and C dynamically (supporting variable class sizes with no hard-coded counts). The default handoff\B03\run_demo.bat command uses synthetic registers only.

## Handoff files (`handoff/B03/`)
- `README.md`, `guide.md` - overview and build guide.
- `contributions.txt`, `results.txt` - who did what, and the verified output.
- `sources.txt` - one source path per line for `javac @handoff\B03\sources.txt`.
- `run_demo.bat`, `setup_poi.bat` - runner and Apache POI setup.
- `B03_uml.drawio`, `B03-uml.png` - UML class diagram.

## Credits
Original B03 authors: see `contributions.txt` (Aiman, Ayesha, Rohma, Hooria).
B02 repairs and extensions: see the B02 section of `contributions.txt`.

## B01 Commands (run from rating-app/)
- Demo (synthetic students, writes out/b03/demo_attendance.xlsx): handoff\B03\run_demo.bat
- Office counts only (no workbook; keep original .xls files outside rating-app/): handoff\B03\run_demo.bat office "C:\CS352\rosters"
