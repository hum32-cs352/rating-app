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
3. Runs ReportTable tests.
4. Runs CSV and TXT writer tests.
5. Runs AssessmentViewer validation tests.
6. Runs the integrated CSV/TXT export demo.
7. Runs the main demonstration.

A successful run ends with:

`===== ALL B08 CHECKS PASSED =====`

The runner does not delete the repository's entire `out/` directory. It removes only the B08 build directory. Before the Main demonstration, it removes only the two fixed B08 overview output files.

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
- `ReportTable.java` - validates table headings and rows and protects internal arrays through defensive copies.
- `ReportWriter.java` - common export interface.
- `CsvReportWriter.java` - UTF-8 CSV export, special-character quoting and overwrite protection.
- `TextReportWriter.java` - UTF-8 TXT export, separator escaping and em-dash representation for null cells.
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
- Existing export files are not overwritten.

## Generated reports

The main demonstration creates:

- `reports/CS352_2026_SemesterII_B_overview.csv`
- `reports/CS352_2026_SemesterII_B_overview.txt`

The integrated demo verifies six CSV/TXT exports:

- Overview CSV and TXT
- Selected activities CSV and TXT
- Reflection details CSV and TXT

## Existing output files

The writers use `CREATE_NEW`. If an output file already exists, the writer throws `FileAlreadyExistsException` rather than overwriting it.

For a manual Main export run, remove or move the corresponding existing output file first.

The integrated demo creates a fresh temporary output directory for each run.

The complete runner removes the two fixed Main overview files before the Main demonstration. Other report files are preserved.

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