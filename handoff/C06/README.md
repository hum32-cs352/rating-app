# C06 — Direct Assessment: Midterm (A2)

## Overview
This module implements the `domain.midterm` package for CS-352 (2026-Semester-II), integrating Direct Midterm Assessment (`A2`) with existing A02 (`Faculty`, `Student`, `SectionName`) and C04 (`Direct`, `AssessmentRecord`, `AssessmentMatrix`) components without modifying upstream source files.

## Files in `src/domain/midterm/`
- `Mid.java` — Final subclass of `pilot.c04.assessment.Direct` representing a shared midterm exam (`A2`) with maximum marks, preparing `Faculty`, and question paper `File`.
- `MidtermRecord.java` — Final subclass of `pilot.c04.assessment.AssessmentRecord` storing obtained marks, answer script `File`, percentage calculation, and `Rating` classification (`Excellent`, `Good`, `Average`, `Below-Average`).
- `ExamFiles.java` — Utility class for safe UTF-8 text writing (`CREATE_NEW`, rejecting overwrites) and reading.
- `Main.java` — Supplied CLI driver demonstrating rating scenarios (`18/25`, `18/30`, `18/20`).
- `MidtermDemo.java` — Automated verification suite (`testMid`, `testRecord`, `testFiles`, and `showMatrix` integrating A1 Reflection and A2 Midterm in a 3 x 2 `AssessmentMatrix`).

## How to Build and Run (JDK 17)
From the repository root:
```bat
javac --release 17 -encoding UTF-8 -d out/C06 @handoff/C06/sources.txt
java -cp out/C06 domain.midterm.MidtermDemo
java -cp out/C06 domain.midterm.Main 25 18
java -cp out/C06 domain.midterm.Main 30 18
java -cp out/C06 domain.midterm.Main 20 18