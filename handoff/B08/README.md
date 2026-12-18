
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
- `out/` - generated compiled classes
- `reports/` - generated demonstration reports

## How to run

Run commands from the repository root.

### Recommended: Complete B08 verification

```powershell
.\handoff\B08\run_report.bat
```

The runner:
1. Compiles all sources using Java 17.
2. Runs ReportTable tests.
3. Runs CSV and TXT writer tests.
4. Runs AssessmentViewer validation tests.
5. Runs the integrated CSV/TXT export demo.
6. Runs the main demonstration.

A successful run ends with:

`===== ALL B08 CHECKS PASSED =====`

The runner recreates out/ and removes only the two fixed B08 Main demonstration output files before running the Main demonstration. Other report files are preserved.

### Manual compilation

```powershell
javac --release 17 -encoding UTF-8 -d out @handoff\B08\sources.txt
```

### Run CSV export

```powershell
java -cp out pilot.b08.report.Main csv
```

### Run TXT export

```powershell
java -cp out pilot.b08.report.Main txt
```

### Run integrated export verification

```powershell
java -cp out pilot.b08.report.IntegratedReportDemo
```

## Implementation

- `AssessmentViewer.java` - displays assessment overviews, selected activities and reflection answers.
- `ReportTable.java` - validates table dimensions and protects its internal arrays through defensive copies.
- `ReportWriter.java` - common export interface.
- `CsvReportWriter.java` - UTF-8 CSV export, escaping and overwrite protection.
- `TextReportWriter.java` - UTF-8 TXT export with em-dash representation for null cells.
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
- CSV null cells represented as empty fields.
- TXT null cells represented as an em dash.
- Existing export files are not overwritten.

## Generated reports

The main demonstration creates:

- `reports/CS352_2026_SemesterII_B_overview.csv`
- `reports/CS352_2026_SemesterII_B_overview.txt`

The integrated demo creates a separate directory under `reports/` containing six files:

- Overview CSV and TXT
- Selected activities CSV and TXT
- Reflection details CSV and TXT

The integrated demo verifies the contents of both formats.

## Existing output files

The writers use `CREATE_NEW`. If an output file already exists, the writer throws `FileAlreadyExistsException` rather than overwriting it.

For another Main export run, remove or move the corresponding existing output file first.

The integrated demo creates a fresh temporary output directory for each run.

When using the complete runner, the two fixed Main demonstration output files are removed before the Main demonstration runs. The integrated demo creates a fresh temporary directory each time.

## Handoff files

- `Assignment responsibilities.pdf` - original B08 requirements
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
