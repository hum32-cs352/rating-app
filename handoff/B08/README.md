# B08 - Student Assessment Viewer and CSV/TXT Export

Hum32@CS352 | B02 Integration Team

A Java 17 module that displays student assessment reports and exports them in CSV and TXT formats.

## Requirements

- JDK 17
- Windows PowerShell or Command Prompt
- No external libraries required

## Folder layout

- `src/pilot/b08/report/` - B08 implementation, formatters and tests
- `handoff/B08/` - runner, source list, README, UML and test documentation
- `out/B08/` - generated B08 compiled classes
- `reports/` - generated demonstration reports

## How to run

Run commands from the repository root.

### Recommended: Complete B08 verification

```powershell
.\handoff\B08\run_report.bat
```

The runner:

1. Removes and recreates only `out/B08/`.
2. Compiles all sources using Java 17.
3. Runs ReportTable tests (18 checks).
4. Runs CSV and TXT writer tests (24 checks).
5. Runs AssessmentViewer validation tests (13 checks).
6. Runs the integrated CSV/TXT export demo (six export files).
7. Runs the main demonstration for CSV and for TXT.

The demos run with `out/B08/` as the working directory, so every generated report file is created inside `out/B08/` and is removed with the build directory on the next run.

A successful run ends with:

`===== ALL B08 CHECKS PASSED =====`

The runner does not delete the repository's entire `out/` directory. It removes only `out/B08/`. It contains no `del` command and never touches files outside `out/B08/`.

### Manual compilation

```powershell
javac --release 17 -encoding UTF-8 -d out\B08 @handoff\B08\sources.txt
```

### Run the Main demonstration

```powershell
java -cp out\B08 pilot.b08.report.Main
```

### Run individual tests

```powershell
java -cp out\B08 pilot.b08.report.ReportTableTest
java -cp out\B08 pilot.b08.report.ReportWriterTest
java -cp out\B08 pilot.b08.report.AssessmentViewerValidationCheck
```

### Run integrated export verification

```powershell
java -cp out\B08 pilot.b08.report.IntegratedReportDemo
```

## Implementation

- `AssessmentViewer.java` - displays assessment overviews, selected activities and reflection answers.
- `ReportTable.java` - validates table headings and rows, protects internal arrays through defensive copies and produces aligned, escaped text with `toText()`.
- `ReportWriter.java` - common export interface.
- `CsvReportWriter.java` - UTF-8 CSV export, special-character quoting and overwrite protection.
- `TextReportWriter.java` - UTF-8 TXT export. It writes `ReportTable.toText()` directly and refuses to overwrite files.
- `MidtermRecordFormatter.java` - formats C06 midterm marks, percentages and ratings.
- `ProjectRecordFormatter.java` - formats C07 project marks and pending marking.
- `IntegratedReportDemo.java` - verifies CSV and TXT output for three report tables.
- `Main.java` - main demonstration entry point.
- `DemoData.java` - demonstration assessment data.
- `RecordFormatter.java` - formatter extension interface.

## Report behavior

The demonstration includes:

- Assessment overview.
- Selected activities in the requested order: A3, A1.
- A1 reflection details with six questions.
- Missing records displayed as `Missing`.
- Unmarked projects displayed as `Pending marking`.
- Zero marks preserved as `0`.
- C06 midterm rating and percentage.
- Unsupported records displayed as `Display format unavailable`.
- CSV null cells represented as empty fields.
- TXT null cells represented as an em dash.
- TXT cells escaped so they cannot break the table: `\\`, `\|`, `\t`, `\r` and `\n`.
- TXT columns aligned with a ` | ` separator.
- Existing export files are not overwritten.

## Generated reports

When run through `run_report.bat`, the demos create their files under `out/B08/`:

- `out/B08/reports/CS352_2026_SemesterII_B_overview.csv`
- `out/B08/reports/CS352_2026_SemesterII_B_overview.txt`
- `out/B08/reports/B08-integrated-*/` - six files: overview, selected and reflection, each as CSV and TXT

## Existing output files

The writers use `CREATE_NEW`. If an output file already exists, the writer throws `FileAlreadyExistsException` rather than overwriting it.

`run_report.bat` removes and recreates `out/B08/` before every run, so the demos always start with no old output. No file is deleted outside `out/B08/`.

If you run Main by hand from the repository root, it writes to `reports/`. Move or remove an existing file there yourself before running it again.

## Handoff files

- `sources.txt` - compilation source list
- `README.md` - setup and execution instructions
- `run_report.bat` - complete B08 test runner
- `uml.drawio` - editable UML diagram
- `uml.png` - UML image
- `contributions.txt` - team contribution record
- `test-results.txt` - observed test results

## Contributions

See `contributions.txt` for the detailed B02 implementation and review credits.

Original B08 work is retained and credited. B02 integration changes and additional tests are documented separately.