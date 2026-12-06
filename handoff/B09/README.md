# B09 - Saving the office student roster

**Team:** B09 5-Thrives (coordinator: Syed Farzan Ahmed) | **Course:** CS-352 | **JDK:** 17
**Package:** `pilot.b09.student`

## Module summary

At the end of the day the department office saves its student roster; the next morning it
reopens the file and sees the same students, in the same order, with seat number, name,
section and optional enrolment number intact.

| File | Purpose |
|---|---|
| `src/pilot/b09/student/StudentRepository.java` | Interface: `save(List<Student>)`, `load()` (both throw `IOException`) |
| `src/pilot/b09/student/CsvStudentRepository.java` | Final CSV implementation of the interface |
| `src/pilot/b09/student/Main.java` | Supplied demonstration (two invented students) |
| `src/pilot/b09/student/StudentRepositoryTest.java` | Test driver; writes `test-results.txt` and, after all cases pass, `capacity-results.txt` |

`Student` and `SectionName` come from A02 (package `domain`) and are reused unchanged.

**File format.** UTF-8 CSV with the exact header `seatNo,name,sectionName,enrolmentNo`. Saving
quotes only fields containing a comma, double quote, CR or LF (a quote inside is doubled), writes
CRLF after every record including the last, and no BOM. Loading accepts CRLF or LF and an optional
BOM. A header-only file is an empty roster; a zero-byte file is invalid. An absent enrolment number
is an empty field: it reloads as Java `null` and Main shows "Not recorded". Enrolment numbers are
text, so `000123` keeps its leading zeros.

**Constructor.** `CsvStudentRepository(Path rosterFile)` throws `IllegalArgumentException` for a
null or empty path and stores the path in a private final field.

**Saving** validates the whole roster first (non-null list and elements, non-blank seat without
outer whitespace and name, a section, enrolment null or non-blank without outer whitespace, no
duplicate seats). An invalid roster throws `IllegalArgumentException` before the target is touched.
The caller creates the parent folder. The complete file is written to a temporary file in the same
folder and installed with an atomic move; if atomic replacement is unsupported an `IOException` is
reported. The temporary file is cleaned up on every exit.

**Loading** reads strict UTF-8, parses complete CSV records (including quoted multiline values),
validates the header, field count and every student, and returns a new list of new `Student`
objects in file order. Any problem throws an `IOException` naming the file and the logical record
number (header = 1).

## UML

![B09 UML](B09_UML.png)

The editable diagram with all three tabs is `B09_UML.drawio`. The code adds private helper methods
(including the capacity experiment) that the UML does not draw.

## Compile and run (from the repository root, Windows Command Prompt)

```
if not exist out\B09 mkdir out\B09
javac --release 17 -d out\B09 src\domain\SectionName.java src\domain\Student.java ^
src\pilot\b09\student\*.java
java -cp out\B09 pilot.b09.student.Main save
java -cp out\B09 pilot.b09.student.Main load
git rev-parse HEAD
java -cp out\B09 pilot.b09.student.StudentRepositoryTest COMMIT_ID
```

`COMMIT_ID` is the full 40-character output of `git rev-parse HEAD`. Compiled output stays in the
local `out/` folder and is not committed.

## Tests

The driver reads fixtures from `handoff/B09/test-data/` and the 16 cases of
`handoff/B09/expected-results.txt`, and writes `handoff/B09/test-results.txt` (testedCommit,
timestamp, Java version and vendor, expected | actual | PASS or FAIL per case, totals, errors).
Cases: load 0, 1, 2 and 200 students; save 0, 1, 2 and 200 students byte-for-byte against the
fixtures; a 200-student round trip; duplicate seat, malformed CSV, wrong header and missing file
(all `IOException`); quoted fields (comma, double quote, embedded line feed, Unicode) for load and
save; and rejected invalid saves (null list, null element, duplicate seats) that leave the file
unchanged. Fixtures contain invented data only and were generated independently of `save()`.
After the report is written, any failed case makes the run end with `AssertionError`.

## Capacity experiment

After all 16 cases pass, the same `StudentRepositoryTest COMMIT_ID` run also tries 1,000, then 10,000, then 50,000 synthetic students, stops at the first
failure and records student count, file size, save and load times, correctness, JDK version and
available Java heap in `capacity-results.txt`. It reports the largest successfully tested roster
under those conditions, not an absolute maximum. If a required case fails, the experiment is not run.
