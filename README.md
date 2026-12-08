# codility-cmp

Compose Multiplatform app (Android, Desktop, iOS) for Codility and live-coding interview practice:
59 algorithm tasks (Codility Lessons 1–17, Future Training, and 11 interview staples) and 20 UI
component tasks (12 widgets plus 8 interview widgets), with an Interview mode on every task. A search bar on the home screen filters
both lists. Every task's Code tab has a language picker: algorithms in Kotlin, Dart and JavaScript;
components in Compose, Flutter and React.

| Lesson | Tasks |
|---|---|
| 1 Iterations | BinaryGap |
| 2 Arrays | CyclicRotation, OddOccurrencesInArray |
| 3 Time Complexity | FrogJmp, PermMissingElem, TapeEquilibrium |
| 4 Counting Elements | FrogRiverOne, PermCheck, MaxCounters, MissingInteger |
| 5 Prefix Sums | PassingCars, CountDiv, GenomicRangeQuery, MinAvgTwoSlice |
| 6 Sorting | Distinct, MaxProductOfThree, Triangle, NumberOfDiscIntersections |
| 7 Stacks and Queues | Brackets, Fish, Nesting, StoneWall |
| 8 Leader | Dominator, EquiLeader |
| 9 Maximum Slice | MaxProfit, MaxSliceSum, MaxDoubleSliceSum |
| 10 Prime and Composite | CountFactors, MinPerimeterRectangle, Peaks, Flags |
| 11 Sieve of Eratosthenes | CountSemiprimes, CountNonDivisible |
| 12 Euclidean Algorithm | ChocolatesByNumbers, CommonPrimeDivisors |
| 13 Fibonacci Numbers | FibFrog, Ladder |
| 14 Binary Search | MinMaxDivision, NailingPlanks |
| 15 Caterpillar Method | AbsDistinct, CountTriangles, MinAbsSumOfTwo, CountDistinctSlices |
| 16 Greedy | MaxNonoverlappingSegments, TieRopes |
| 17 Dynamic Programming | NumberSolitaire, MinAbsSum |
| Future Training | ArrayInversionCount |
| Interview · Hashing | Two Sum, Group Anagrams, Top K Frequent |
| Interview · Sliding window & intervals | Longest Substring, Merge Intervals, Rate Limiter |
| Interview · Graphs | Number of Islands, Course Schedule (topological sort), Dijkstra |
| Interview · Design | LRU Cache (O(1) get/put), Trie Autocomplete |

## UI component tasks

These are modelled on Codility's front-end and mobile tasks, where you build a widget to a spec and
hidden tests check its behaviour through test IDs. The 12 tasks are written from scratch: Like button,
Star rating, Bounded counter, Accordion, Todo list, Pagination, Password strength, Search filter, Tabs,
Tag selector, Shopping cart and Signup form. Each has three tabs: **Preview** (the live widget), **Spec** (requirements and test tags)
and **Code**. The grading tests are in `commonTest/ComponentTasksTest.kt` (`runComposeUiTest`) and run
on desktop and the iOS simulator. Sources live in `components/`, wrapped in `// region component:<Id>`.

## Interview widgets

Eight mobile live-coding staples, in the **Interview · Async UI** and **Interview · Stateful UI** groups:
Debounced search, Paginated list, Pull-to-refresh feed (one sealed UI state), OTP input, Stopwatch,
Form wizard, Undo/redo editor and Tic-tac-toe. The async ones come with a given fake API
(`components/FakeApis.kt`) that adds latency and records calls, so tests drive the clock and check
things like "typing `ind` quickly sends exactly one request" and "a stale response never overwrites
newer results". Same tests exist for the Flutter (`pump(duration)`) and React (Vitest fake timers)
versions.

## Interview mode

Every algorithm and widget has a fourth tab, **Mock**:
1. Pick 15/30/45/60 minutes and a language (Kotlin/Dart/JS or Compose/Flutter/React).
2. The timer starts; the problem (or widget spec) is shown with an editor that starts from the
   **signatures only**: bodies are stubbed with TODO, given code (fake APIs, data types) is kept.
3. **Hint** shows the approach summary; **Reveal solution** needs two taps; after time is up or
   **End**, switch between your code and the reference.

The timer keeps running when you switch to Run/Quiz/Code (the tab label shows the countdown).
The home screen has "Random live-coding task", "Random any task" and "Random interview widget".

## Big O track

A third home tab teaches time complexity in 8 lessons: What is Big O, O(1), O(log n), O(n),
O(n log n), O(n²), O(2ⁿ), and a case study (MissingInteger solved in O(n²), O(n log n) and O(n)).
Each lesson has:
- **Learn**: the concept, how to spot it in code, and a Codility tip.
- **Measure**: runs real implementations at growing n with a step counter (`Ops`), then shows a
  log-scale chart, a table and the growth factor ("n ×4 → binary search +2 steps, linear ×4").
  Steps are counted, not timed, so the numbers are exact and the same on every device.
- **Code**: the measured code in Kotlin, Dart and JavaScript (`composeApp/solutions/bigo_dart`,
  `bigo_js`). `tools/cross/verify.sh` checks each port returns the same result **and counts the
  same steps** as Kotlin.

Plus a **Spot the complexity** quiz: 14 snippets, pick the class, see why. The score is saved.

## Algorithm tasks

Each task has three tabs:
- **Run**: statement, editable test cases (one per line; multi-part inputs use `;`, e.g. `[3, 8, 9]; 2`),
  and a **Stress** button that times a worst-case input.
- **Quiz**: random small input, you predict the output. Scores are saved per task and survive app
  restarts (SharedPreferences / NSUserDefaults / java.util.prefs, see `ScoreStore.kt`); "Reset scores"
  on the task list clears them.
- **Code**: the real solution with Kotlin highlighting, editable as a scratchpad (edits don't execute).

Layout:
- `composeApp/src/commonMain/kotlin/dev/suryo/codility/tasks/` solutions, one file per lesson. Each is
  wrapped in `// region solution:<TaskId>` … `// endregion`; a Gradle task copies those blocks into the
  generated `SOLUTION_SOURCES` map that the Code tab shows.
- `TaskCatalog.kt` statements, samples, quiz generators, stress inputs.
- `commonTest/TasksTest.kt` Codility examples, brute-force cross-checks for every algorithm, catalog checks.

Add a task: write the solution in `tasks/` inside a `// region solution:<Id>` block, add a
`CodilityTask(id = "<Id>", ...)` to `TASKS`, add tests.

## Other languages

`composeApp/solutions/` holds the same solutions in other languages, one file per task:
`dart/` and `js/` (algorithms, Codility-style `solution(...)`), `flutter/` and `react/` (components,
same test ids as `Key(...)` / `data-testid`). They are embedded into the app at build time.

They are tested, not just shown:

```bash
tools/cross/verify.sh     # every Dart + JS algorithm vs Kotlin's answers on sample + 150 random inputs per task
tools/ui_check/run.sh     # Flutter widget tests + React (Vitest) tests mirroring ComponentTasksTest
```

## Run

```bash
./gradlew :composeApp:run                      # desktop
./gradlew :composeApp:installDebug             # android (device/emulator)
./gradlew :composeApp:desktopTest              # tests on JVM (129 tests)
./gradlew :composeApp:iosSimulatorArm64Test    # tests on iOS simulator
```

## iOS

Open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` scheme. The "Compile Kotlin Framework"
build phase calls `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode`, so no manual Gradle step.

For a real device, set `TEAM_ID` in `iosApp/Configuration/Config.xcconfig`.

Command-line simulator build:

```bash
cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp -sdk iphonesimulator \
  -destination 'platform=iOS Simulator,name=iPhone 17' -derivedDataPath build \
  CODE_SIGNING_ALLOWED=NO build
```
