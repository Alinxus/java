# CGPA Calculator

Desktop Java Swing application for calculating cumulative GPA with flexible grading scales.

## Features
- Course table for tracking credits and grade points.
- Adjustable grading scale between 1 and 20 (covers 5, 7, 10 systems).
- Weighted CGPA calculation plus normalized out-of-10 display.
- Action buttons for adding, removing, and clearing entries.
- Validation to catch missing or out-of-range values before calculation.

## Requirements
- Java Development Kit (JDK) 8 or newer on the system `PATH`.

## Running the App
```bash
javac src/CGPACalculatorApp.java
java -cp src CGPACalculatorApp
```

## Using the UI
1. **Set scale**: choose the grading scale via `Scale max`.
2. **Add course**: fill course name (optional), credits, grade point, then click `Add to list`. Empty names auto-fill (`Course n`).
3. **Review table**: each row shows course info; select a row to enable removal.
4. **Manage rows**: `Remove selected` deletes highlighted row, `Clear all` resets the table and summary.
5. **Calculate**: press `Calculate CGPA` to update the summary panel. Summary shows CGPA on the chosen scale, total credits, and normalized value when the scale differs from 10.

## Code Structure
- `CGPACalculatorApp`: JFrame subclass, builds layout in constructor.
- **Model components**
  - `DefaultTableModel model`: holds course data.
  - `JTable table`: renders model with centered numeric columns.
- **Form controls**
  - `JTextField courseField`: free-text course name.
  - `JSpinner creditsSpinner`: positive credit values (0.5 step).
  - `JSpinner gradeSpinner`: grade point limited by selected scale.
  - `JSpinner scaleSpinner`: grading scale; listener syncs grade spinner.
- **Summary labels**
  - `resultLabel`: CGPA with scale.
  - `totalCreditsLabel`: accumulated credits.
  - `normalizedLabel`: CGPA normalized to 10 (hidden when scale is 10).
- **Core methods**
  - `addCourseFromForm()`: validates form inputs, inserts row, resets form.
  - `removeSelectedRow()`: deletes highlighted table row.
  - `clearAllRows()`: empties model and resets summary labels.
  - `calculateCgpa()`: validates table entries, computes weighted average, updates summary.
  - `createScaleListener()`: adjusts grade spinner step/max when scale changes.
  - `toDouble()`: parses table cell data into numbers for calculations.

