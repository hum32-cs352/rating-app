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
| `src/pilot/b09/student/CsvStudentRepository.java` | CSV implementation of the interface |
| `src/pilot/b09/student/Main.java` | Supplied demonstration (two invented students) |
| `src/pilot/b09/student/StudentRepositoryTest.java` | Test driver (writes `test-results.txt`; `capacity` mode writes `capacity-results.txt`) |

`Student` and `SectionName` come from A02 (package `domain`) and are reused unchanged.

**File format.** UTF-8 CSV. Header `seatNo,name,section,enrolment`, then one row per student in
roster order, each ending with a line feed. Fields containing a comma, a double quote or a line
break are quoted, and a quote inside a quoted field is doubled. An absent enrolment number is an
empty field: it reloads as Java `null` and Main shows "Not recorded". Enrolment numbers are text,
so `000123` keeps its leading zeros.

**Saving** validates the whole roster first (no null roster or student, non-empty seat number and
name, a section, no duplicate seat numbers, enrolment null or non-empty), writes a temporary file
beside the target, forces it to disk and replaces the target in one step. An invalid roster throws
`IllegalArgumentException` and leaves the earlier saved file untouched.

**Loading** reads strict UTF-8, parses CSV (including quoted multiline fields, LF/CRLF endings and
a BOM), validates the header and every record, and returns the students in file order. Any problem
throws an `IOException` naming the file and the record.

## UML

![B09 UML](B09_UML.png)

The editable diagram with all three tabs is `B09_UML.drawio`.

## Compile and run (from the repository root)

```
mkdir -p out
javac -d out src/domain/*.java src/pilot/b09/student/*.java
java -cp out pilot.b09.student.Main save
java -cp out pilot.b09.student.Main load
java -cp out pilot.b09.student.StudentRepositoryTest <full-40-character-commit-id>
java -cp out pilot.b09.student.StudentRepositoryTest capacity
```

`<full-40-character-commit-id>` is the output of `git rev-parse HEAD`. Adjust the `javac` source list
to wherever A02's `Student` and `SectionName` live in `integration`. Compiled output stays in the
local `out/` folder and is not committed.

## Tests

The driver reads fixtures from `handoff/B09/test-data/` and expected outcomes from
`handoff/B09/expected-results.txt`, runs 32 cases and writes `handoff/B09/test-results.txt`
(expected | actual | PASS/FAIL, totals, tested commit, JDK, time, errors). If any case fails, or
the report cannot be written, the run fails. Cases cover 0, 1, 2 and 200 students, quoted and
Unicode values, CRLF and BOM files, duplicate seats, malformed CSV, invalid UTF-8, a missing file,
blank or space-padded enrolment numbers (rejected by A02 Student), overwriting a larger file with a smaller roster, and rejected invalid rosters. The golden CSV
fixtures were produced by an independent script, not by `save()`. All student data is invented.

## Capacity

`StudentRepositoryTest capacity` tries 1,000, then 10,000, then 50,000 students, stops at the first
failure or at 50,000, and records file size, save/load time, JDK, heap and correctness in
`capacity-results.txt`.

## Limits

* Duplicate seat numbers are rejected when saving and loading.
* B09 stores student identities only; assessments, attendance and Excel reading belong to other teams.
