<!-- ═══════════════════════════════ HERO ═══════════════════════════════ -->
<p align="center">
  <img src="./assets/header.svg" width="100%" alt="Codility Practice. Algorithms, UI widgets and Big O, with a timed interview mode. Android, iOS and Desktop from one Compose Multiplatform codebase."/>
</p>

<h1 align="center">
  Codility Practice <img src="https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Objects/Laptop.png" width="40"/>
</h1>

<p align="center">
  <img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=20&duration=2800&pause=700&color=FB923C&center=true&vCenter=true&width=720&lines=%F0%9F%A7%AE+59+algorithm+tasks%2C+Codility+Lessons+1%E2%80%9317;%F0%9F%A7%A9+20+UI+widgets+in+Compose%2C+Flutter%2C+React;%E2%8F%B1%EF%B8%8F+Timed+interview+mode+with+hint+and+reveal;%F0%9F%93%88+Big+O+lessons+with+real+step+counts;%F0%9F%93%B1+Android+%C2%B7+iOS+%C2%B7+Desktop%2C+one+codebase" alt="Typing SVG"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.2.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white"/>
  <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.9.2-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white"/>
  <img src="https://img.shields.io/badge/Material%203-FB923C?style=for-the-badge&logo=materialdesign&logoColor=white"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white"/>
  <img src="https://img.shields.io/badge/iOS%2017.2+-000000?style=for-the-badge&logo=apple&logoColor=white"/>
  <img src="https://img.shields.io/badge/Desktop%20JVM-1c1b19?style=for-the-badge&logo=openjdk&logoColor=white"/>
  <img src="https://img.shields.io/badge/TESTS-PASSING-2ea44f?style=for-the-badge&logo=checkmarx&logoColor=white"/>
</p>

<!-- ═══════════════════════════════ ABOUT ═══════════════════════════════ -->
<h2><img src="https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Activities/Bullseye.png" width="32"/> What It Is</h2>

A pocket gym for coding interviews. Every Codility lesson task, the live-coding staples interviewers love, and the UI widgets mobile and front-end rounds ask you to build. Run the cases, take a quiz, read the code in three languages, or put yourself on the clock in **Interview mode**.

```kotlin
object CodilityPractice : App {
    override val platforms = listOf("Android", "iOS", "Desktop")

    override val tracks = mapOf(
        "algorithms" to 59,  // Lessons 1–17, Future Training, 11 interview staples
        "ui widgets" to 20,  // 12 Codility-style widgets + 8 interview widgets
        "big o"      to 8,   // concept, measured runs, code
    )

    override val languages = mapOf(
        "algorithms" to listOf("Kotlin", "Dart", "JavaScript"),
        "widgets"    to listOf("Compose", "Flutter", "React"),
    )

    override val interviewMode = "15 · 30 · 45 · 60 min, signatures only, hint and reveal"
}
```

<table>
<tr>
<td align="center" width="25%">
<img src="https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Activities/Puzzle%20Piece.png" width="44"/><br/>
<b>59 + 20</b><br/><sub>Algorithm and UI tasks</sub>
</td>
<td align="center" width="25%">
<img src="https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Objects/Test%20Tube.png" width="44"/><br/>
<b>129 + 127</b><br/><sub>Tests on JVM and iOS simulator</sub>
</td>
<td align="center" width="25%">
<img src="https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Travel%20and%20places/Globe%20with%20Meridians.png" width="44"/><br/>
<b>9,010 cases</b><br/><sub>Dart and JS match Kotlin</sub>
</td>
<td align="center" width="25%">
<img src="https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Travel%20and%20places/Stopwatch.png" width="44"/><br/>
<b>4 time limits</b><br/><sub>Mock interview on every task</sub>
</td>
</tr>
</table>

<!-- ═══════════════════════════════ SCREENS ═══════════════════════════════ -->
<h2><img src="https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Objects/Mobile%20Phone.png" width="32"/> Screens</h2>

<table>
<tr>
<td align="center" width="33%"><img src="./assets/screens/home.png" width="240" alt="Home with search, Algo/UI/Big O tabs and Interview mode card"/><br/><sub><b>Home</b> · search, tabs, random interview</sub></td>
<td align="center" width="33%"><img src="./assets/screens/run.png" width="240" alt="BinaryGap Run tab with test cases and results"/><br/><sub><b>Run</b> · edit cases, see results</sub></td>
<td align="center" width="33%"><img src="./assets/screens/code.png" width="240" alt="Code tab with Kotlin, Dart and JavaScript picker"/><br/><sub><b>Code</b> · Kotlin, Dart, JavaScript</sub></td>
</tr>
<tr>
<td align="center" width="33%"><img src="./assets/screens/mock.png" width="240" alt="Interview mode with countdown timer and starter code"/><br/><sub><b>Mock</b> · timer, hint, starter code</sub></td>
<td align="center" width="33%"><img src="./assets/screens/bigo.png" width="240" alt="Big O Measure tab with log-scale chart"/><br/><sub><b>Big O</b> · measured, not guessed</sub></td>
<td align="center" width="33%"><img src="./assets/screens/widget.png" width="240" alt="Star rating widget code in Flutter"/><br/><sub><b>Widgets</b> · Compose, Flutter, React</sub></td>
</tr>
</table>

<!-- ═══════════════════════════════ STACK ═══════════════════════════════ -->
<h2><img src="https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Hand%20gestures/Mechanical%20Arm.png" width="32"/> Built With</h2>

<p align="center">
  <img src="https://skillicons.dev/icons?i=kotlin,androidstudio,swift,dart,flutter,js,react,gradle&theme=dark&perline=8" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Compose%20UI%20Test-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white"/>
  <img src="https://img.shields.io/badge/expect%20%2F%20actual-7F52FF?style=flat-square&logo=kotlin&logoColor=white"/>
  <img src="https://img.shields.io/badge/Gradle%208.14-02303A?style=flat-square&logo=gradle&logoColor=white"/>
  <img src="https://img.shields.io/badge/AGP%208.12-3DDC84?style=flat-square&logo=android&logoColor=white"/>
  <img src="https://img.shields.io/badge/Xcode-147EFB?style=flat-square&logo=xcode&logoColor=white"/>
  <img src="https://img.shields.io/badge/flutter__test-02569B?style=flat-square&logo=flutter&logoColor=white"/>
  <img src="https://img.shields.io/badge/Vitest-6E9F18?style=flat-square&logo=vitest&logoColor=white"/>
  <img src="https://img.shields.io/badge/Testing%20Library-E33332?style=flat-square&logo=testinglibrary&logoColor=white"/>
</p>

<!-- ═══════════════════════════════ FEATURES ═══════════════════════════════ -->
<h2><img src="https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Travel%20and%20places/Rocket.png" width="32"/> What's Inside</h2>

<table>
<tr>
<td width="50%" valign="top">

### 🧮 Algorithm tasks
**Run** editable cases (multi-part inputs use `;`, e.g. `[3, 8, 9]; 2`) plus a **Stress** button that times a worst case. **Quiz** gives a random small input and you predict the output; scores survive restarts. **Code** shows the real solution, highlighted and editable as a scratchpad.

</td>
<td width="50%" valign="top">

### 🧩 UI component tasks
Modelled on Codility's front-end and mobile rounds: build a widget to a spec, hidden tests check it through test IDs. **Preview** is the live widget, **Spec** lists requirements and tags, **Code** has Compose, Flutter and React versions.

</td>
</tr>
<tr>
<td width="50%" valign="top">

### ⏱️ Interview mode
A **Mock** tab on every task. Pick 15/30/45/60 min and a language. The editor starts from **signatures only**: bodies stubbed, given code (fake APIs, data types) kept. **Hint** shows the approach, **Reveal** needs two taps. The timer keeps running across tabs.

</td>
<td width="50%" valign="top">

### 📈 Big O track
8 lessons from O(1) to O(2ⁿ) plus a MissingInteger case study. **Learn** the concept, **Measure** real code at growing n with a step counter and a log-scale chart, read the **Code** in three languages. Plus a 14-snippet *Spot the complexity* quiz.

</td>
</tr>
<tr>
<td width="50%" valign="top">

### 🌐 Async interview widgets
Debounced search, paginated list, pull-to-refresh feed, OTP input, stopwatch, form wizard, undo/redo editor, tic-tac-toe. Async ones get a fake API with latency, so tests check things like *"typing `ind` fast sends one request"* and *"a stale response never wins"*.

</td>
<td width="50%" valign="top">

### ✅ Tested in every language
Dart and JS ports are run against Kotlin's answers on samples plus 150 random inputs per task. Big O ports must match the **step count** too. Flutter and React widgets have the same tests as Compose, through `Key(...)` and `data-testid`.

</td>
</tr>
</table>

<details>
<summary><b>📚 All 59 algorithm tasks</b></summary>
<br/>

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
| 🎤 Interview · Hashing | Two Sum, Group Anagrams, Top K Frequent |
| 🎤 Interview · Sliding window & intervals | Longest Substring, Merge Intervals, Rate Limiter |
| 🎤 Interview · Graphs | Number of Islands, Course Schedule (topological sort), Dijkstra |
| 🎤 Interview · Design | LRU Cache (O(1) get/put), Trie Autocomplete |

</details>

<details>
<summary><b>🧩 All 20 UI component tasks</b></summary>
<br/>

| Group | Widgets |
|---|---|
| Widgets | Like button, Star rating, Bounded counter, Accordion, Todo list, Pagination, Password strength, Search filter, Tabs, Tag selector, Shopping cart, Signup form |
| 🎤 Interview · Async UI | Debounced search, Paginated list, Pull-to-refresh feed (one sealed UI state) |
| 🎤 Interview · Stateful UI | OTP input, Stopwatch, Form wizard, Undo/redo editor, Tic-tac-toe |

Grading tests live in `commonTest/ComponentTasksTest.kt` and `InterviewWidgetsTest.kt` (`runComposeUiTest`) and run on desktop and the iOS simulator.

</details>

<details>
<summary><b>📈 Big O lessons</b></summary>
<br/>

| Lesson | Measures |
|---|---|
| What is Big O? | Sum of elements O(n) vs sum of all pair products O(n²) |
| O(1) Constant | Sum 1..n by formula vs by loop |
| O(log n) Logarithmic | Binary search vs linear scan |
| O(n) Linear | One pass vs two passes (still O(n)) |
| O(n log n) Linearithmic | Merge sort vs insertion sort |
| O(n²) Quadratic | Nested loops vs hash map |
| O(2ⁿ) Exponential | Subset sum: try every subset vs dynamic programming |
| Case study | MissingInteger in O(n²), O(n log n) and O(n) |

Steps are counted (`Ops`), not timed, so numbers are exact and identical on every device.

</details>

<!-- ═══════════════════════════════ RUN ═══════════════════════════════ -->
<h2><img src="https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Objects/Hammer%20and%20Wrench.png" width="32"/> Run It</h2>

```bash
./gradlew :composeApp:run                      # desktop
./gradlew :composeApp:installDebug             # android device or emulator
./gradlew :composeApp:desktopTest              # tests on JVM (129)
./gradlew :composeApp:iosSimulatorArm64Test    # tests on iOS simulator
```

```bash
tools/cross/verify.sh     # every Dart + JS algorithm vs Kotlin on sample + 150 random inputs per task
tools/ui_check/run.sh     # Flutter widget tests + React (Vitest) tests mirroring the Compose ones
```

<details>
<summary><b>🍎 iOS</b></summary>
<br/>

Open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` scheme. The *Compile Kotlin Framework* build phase calls `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode`, so there is no manual Gradle step. Deployment target is iOS 17.2.

For a real device, set `TEAM_ID` in `iosApp/Configuration/Config.xcconfig`.

Command-line simulator build:

```bash
cd iosApp && xcodebuild -project iosApp.xcodeproj -scheme iosApp -sdk iphonesimulator \
  -destination 'platform=iOS Simulator,name=iPhone 17' -derivedDataPath build \
  CODE_SIGNING_ALLOWED=NO build
```

</details>

<!-- ═══════════════════════════════ LAYOUT ═══════════════════════════════ -->
<h2><img src="https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Objects/Card%20Index%20Dividers.png" width="32"/> Project Layout</h2>

```text
composeApp/
├── src/commonMain/kotlin/dev/suryo/codility/
│   ├── tasks/          # solutions, one file per lesson, // region solution:<Id>
│   ├── components/     # widgets + FakeApis.kt, // region component:<Id>
│   ├── bigo/           # Big O lessons and measured code, // region bigo:<Id>
│   ├── TaskCatalog.kt  # statements, samples, quiz generators, stress inputs
│   ├── InterviewMode.kt, Starter.kt   # mock round and signature-only starter code
│   └── ScoreStore.kt   # quiz scores: SharedPreferences / NSUserDefaults / java.util.prefs
├── src/commonTest/     # Codility examples, brute-force cross-checks, Compose UI tests
└── solutions/          # dart/, js/, flutter/, react/, bigo_dart/, bigo_js/
iosApp/                 # Xcode host app
tools/cross/, tools/ui_check/   # cross-language and widget test runners
```

A Gradle task (`generateSolutionSource`) copies each `// region …` block and every file under `solutions/` into generated maps, so the **Code** tab always shows the code the app actually runs.

<details>
<summary><b>➕ Add a task</b></summary>
<br/>

1. Write the solution in `tasks/` inside `// region solution:<Id>` … `// endregion`.
2. Add `CodilityTask(id = "<Id>", ...)` to `TASKS` in `TaskCatalog.kt`.
3. Add tests in `commonTest/`. Optional: `solutions/dart/<Id>.dart` and `solutions/js/<Id>.js`, checked by `tools/cross/verify.sh`.

</details>

<!-- ═══════════════════════════════ CTA ═══════════════════════════════ -->
<h2 align="center">
  Made by Suryo, mobile engineer
  <img src="https://raw.githubusercontent.com/Tarikul-Islam-Anik/Animated-Fluent-Emojis/master/Emojis/Hand%20gestures/Waving%20Hand.png" width="32"/>
</h2>

<p align="center">
  <a href="https://suryoaji.github.io"><img src="https://img.shields.io/badge/Portfolio-FB923C?style=for-the-badge&logo=googlechrome&logoColor=white"/></a>
  <a href="https://github.com/suryoaji"><img src="https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white"/></a>
  <a href="https://linkedin.com/in/suryoajiw"><img src="https://img.shields.io/badge/LinkedIn-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white"/></a>
</p>

<img src="./assets/footer.svg" width="100%" alt="Happy practicing. suryoaji.github.io"/>
