Team B03 Build, Run & Handoff Guide

## 1. Verify Project Structure
Make sure your files are organized under the project root:
- `src/collection/`  Consolidated `collection` Java classes and demos.
- `src/domain/`  Domain model classes referenced by `collection`.
- `handoff/B03/`  All B03 scripts, source lists, documentation, and test outputs (keep B03 handoff files inside `handoff/B03/`, separate from root starter files).

## 2. Check `sources.txt`
`handoff/B03/run_demo.bat` compiles using `@handoff\B03\sources.txt`.
- List one valid `.java` file path per line (for example, `src/collection/Course.java`, `src/collection/Register.java`, etc., plus required `src/domain/` classes).
- Do not include bullet points, headings, or extra prose inside `sources.txt`.

## 3. Set Up Apache POI (5.2.5)
- `run_demo.bat` checks for `handoff\B03\lib\poi-5.2.5.jar` and runs `handoff\B03\setup_poi.bat` automatically if it is missing.
- Confirm `setup_poi.bat` places `poi-5.2.5.jar` and its required dependency JARs into `handoff\B03\lib\`.

## 4. Compile and Run Demos
Run `handoff/B03/run_demo.bat` from the command prompt or file explorer:
1. Changes directory to the project root.
2. Ensures Apache POI `5.2.5` is present in `handoff\B03\lib\`.
3. Compiles sources with `javac --release 17 -encoding UTF-8` into `out\b03`.
4. Runs `collection.RegisterDemo`, `collection.AttendanceReaderDemo` and `collection.RosterReloadDemo`.
5. Prints `ALL B03 DEMOS PASSED` on success or `B03 DEMO FAILED` on error.

## 5. Office files (private)
Never commit or place original .xls roster files inside the project folder. Store them in an external folder and run: handoff\B03\run_demo.bat office "C:\path\to\rosters".
OfficeCounts uses AttendanceReader to support variable class sizes for First Year, Semester II, Sections A, B, and C (no hard-coded counts). Running handoff\B03\run_demo.bat without arguments uses synthetic registers only. Keep real student data out of logs and screenshots.

## 6. Clean Up Before Pushing to GitHub
- Record your verified test output in `handoff/B03/results.txt` and review `handoff/B03/contributions.txt`.
- Remove temporary build output (`out\b03`; it is already ignored by git) and any temporary test spreadsheets (`.xls`/`.xlsx`) before committing to `team/B03` so the repository stays clean.
## B01 Commands (run from rating-app/)
- Demo (synthetic students, writes out/b03/demo_attendance.xlsx): handoff\B03\run_demo.bat
- Office counts only (no workbook; keep original .xls files outside rating-app/): handoff\B03\run_demo.bat office "C:\CS352\rosters"
