# C09 Integration and Regression Tests

![C09_UML.png](C09_UML.png)

## Commands

Practice run:
```bat
handoff\C09\run_demo.bat
```

Verified run (clean Git clone):
```bat
handoff\C09\run_demo.bat verify
```

## Regression Workbook (Auto-Refresh)

`handoff/C09/C09_regression.xlsx` loads `out/C09/observed_output.csv` via Excel Power Query using a relative path from the workbook location (`..\..\out\C09\observed_output.csv`).

1. Generate the CSV first with `handoff\C09\run_demo.bat` (or `run_demo.bat verify`).
2. Open `handoff\C09\C09_regression.xlsx` in Microsoft Excel on Windows and enable content/refresh if prompted. Data refreshes automatically on open (or manually via **Data → Refresh All** / `Ctrl + Alt + F5`).
3. If `out/C09/observed_output.csv` is missing, Power Query reports a **Missing CSV** error with the expected path.

