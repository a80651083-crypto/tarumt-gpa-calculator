# TAR UMT GPA / CGPA Calculator

An Android app for working out what your GPA and CGPA will be from the marks you
expect to score. Add the subjects you are taking, pick the credit hours, type the
marks you think you will get, and the app converts them to grades using TAR UMT's
grade distribution criteria.

## What it does

- **Add a subject** - pick it from the Diploma in Computer Science (JHMDCS)
  programme structure and the name and credit hours fill in automatically, or
  type any subject by hand.
- **Enter expected marks** - the grade, quality points and marks band update live
  as you type, so you can see straight away what a few extra marks would do.
- **Semester GPA** - recalculated as soon as a subject is added, edited or removed.
- **Running CGPA** - add as many semesters as you like. Each one shows its own GPA
  and the CGPA as it stood at the end of that semester, laid out like the
  Examination Result screen on the student intranet.
- **Saved on device** - everything is stored in SQLite, so it is still there next
  time you open the app.
- **Grade scale reference** - the info button shows the full grade table and how
  the GPA is calculated.

## Grade distribution criteria

| Marks | Grade | Quality Points |
| --- | --- | --- |
| 90 - 100 | A+ | 4.00 |
| 80 - 89 | A | 4.00 |
| 75 - 79 | A- | 3.67 |
| 70 - 74 | B+ | 3.33 |
| 65 - 69 | B | 3.00 |
| 60 - 64 | B- | 2.67 |
| 55 - 59 | C+ | 2.33 |
| 50 - 54 | C | 2.00 |
| 0 - 49 | F | 0.00 |

## How the calculation works

```
quality points for a subject = grade points x credit hours
GPA  = total quality points / total credit hours taken that semester
CGPA = the same totals accumulated across every semester
```

A failed subject still counts in the credit hours taken (so it drags the GPA
down) but earns no credit hours - which is why *Credit Hours Earned* can be lower
than the hours you registered for.

Both figures are shown to four decimal places, matching the intranet.

## Project layout

```
app/src/main/java/com/tarumt/gpacalc/
  data/
    GradeScale.kt      grade bands and marks -> grade conversion
    GpaCalculator.kt   the GPA / CGPA arithmetic
    Programme.kt       JHMDCS programme structure (90 credit hours)
    Models.kt          CourseEntry, Semester, SemesterResult
    DbHelper.kt        SQLite storage (semesters, courses)
    GpaRepository.kt   Compose-observable single source of truth
  ui/
    Navigation.kt      routes
    screens/           HomeScreen, SemesterScreen, AddEditCourseScreen,
                       GradeScaleScreen, Common
    theme/Theme.kt     TAR UMT blue, light and dark
```

## Building

```
./gradlew assembleDebug        # debug APK
./gradlew assembleRelease      # release APK (signed with the debug key)
./gradlew testDebugUnitTest    # unit tests
./gradlew installDebug         # build and install on a connected device
```

Requires the Android SDK; `local.properties` points at it.

## Tests

`app/src/test/java/com/tarumt/gpacalc/GpaCalculatorTest.kt` checks the maths
against a real Examination Result screen - the published GPA, CGPA and credit
hour figures for three sessions - plus grade banding, failed subjects and the
empty case.

```
./gradlew testDebugUnitTest
```
