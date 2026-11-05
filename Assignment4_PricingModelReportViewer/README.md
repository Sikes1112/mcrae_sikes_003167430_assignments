# Assignment 4 — Pricing Model Report Viewer

## Batch 1 foundation

This self-contained NetBeans Ant project copies the instructor-provided RangePricingApplication CodeExample. Packages, model/sample-data logic, Java sources and Swing forms are preserved. The configured main class is UserInterface.Main.PricingMainFrame, the existing Swing login window. At the Batch 1 checkpoint, required Assignment 4 population and reporting were not implemented, and the instructor's sample-order reference defect was unchanged. Batch 2 population is described below.

## Open, build and run

Open this folder directly in NetBeans as a Java Ant project. Java source/target is 1.8. Required AbsoluteLayout and CopyLibs dependencies are bundled under lib/ and referenced through lib/nblibraries.properties. User-specific nbproject/private settings and generated build/dist output are ignored.

From this project directory, use Ant `clean jar` to build and `java -jar dist/RangePricingApplication.jar` to launch the copied Swing application. NetBeans Run Project uses the same PricingMainFrame entry point. The separate TheBusiness.RangePricingApplication console/market demo remains available as instructor reference and is not the configured project launcher.

On this workstation Ant is bundled at:
`/Applications/NetBeans/Apache NetBeans 16.app/Contents/Resources/NetBeans/netbeans/extide/ant/bin/ant`

See this project’s AGENTS.md for the authoritative INFO 5100 coding and batch conventions; preserve that user-provided file unchanged. Audits/planning are maintained outside this repository in INFO5100/Assignment4_Materials. Do not copy private IDE state or build/distribution artifacts into commits.

## Batch 1 verification

- NetBeans-bundled Ant 1.10.8 `clean jar`: passed with OpenJDK 21.0.10.
- Independent `javac --release 8 -proc:none` compile: all 55 Java files passed; existing unchecked-operation/obsolete-source warnings remain.
- All 11 .form files parsed, paired Java files and declared handlers present. All three library JARs passed CRC checks. All copied Java/forms/libraries match the instructor bytes.
- Built manifest selects UserInterface.Main.PricingMainFrame and distributes AbsoluteLayout.jar.
- A direct shell GUI launch aborted in native macOS AWT application registration. Finder subsequently launched a native process named PricingMainFrame from the built JAR. The UI automation tool could not attach to this Java app, so visual interaction and NetBeans Designer/Run remain unverified and require manual review. No GUI changes were made to work around that environment limitation.
- Sample data and all application Java/form files are unchanged. Only the configured main.class differs from the copied public project configuration.

## Batch 2 population and checks

The active `UserInterface.Main.ConfigureABusiness.initialize()` now creates one fresh Business per call: 50 suppliers, the first 30 with 50 products each (1,500 total), and 300 customers with 1–3 orders each. Deterministic loops produce 600 Submitted orders and 3,300 lines, with 1–10 lines per order. Products retain floor/target/ceiling prices; each sale uses its own actual unit price and quantity. Existing Sales/Marketing login accounts remain available. The separate `TheBusiness.ConfigureABusiness` demo is unchanged and is not the startup initializer.

The active initializer uses the Order returned by the master directory for each customer's lines, replacing the old wrong-order sample references. Calling it again returns a separate graph rather than appending records to the first Business. No report functionality has been implemented.

`test/UserInterface/Main/PopulationAcceptanceTest.java` is a main-based Java harness without extra dependencies. From this project folder, compile and run in temporary output directories:

```sh
a4_check_dir=$(mktemp -d)
mkdir "$a4_check_dir/classes" "$a4_check_dir/tests"
rg --files src -g '*.java' > "$a4_check_dir/sources.txt"
javac --release 8 -proc:none -cp lib/absolutelayout/AbsoluteLayout.jar -d "$a4_check_dir/classes" @"$a4_check_dir/sources.txt"
rg --files test -g '*.java' > "$a4_check_dir/tests.txt"
javac --release 8 -proc:none -cp "$a4_check_dir/classes:lib/absolutelayout/AbsoluteLayout.jar" -d "$a4_check_dir/tests" @"$a4_check_dir/tests.txt"
java -Djava.awt.headless=true -cp "$a4_check_dir/classes:$a4_check_dir/tests:lib/absolutelayout/AbsoluteLayout.jar" TheBusiness.ReportAcceptanceTest
java -Djava.awt.headless=true -cp "$a4_check_dir/classes:$a4_check_dir/tests:lib/absolutelayout/AbsoluteLayout.jar" UserInterface.Reports.ReportViewerAcceptanceTest
java -Djava.awt.headless=true -cp "$a4_check_dir/classes:$a4_check_dir/tests:lib/absolutelayout/AbsoluteLayout.jar" UserInterface.Main.PopulationAcceptanceTest
```

Batch 2 verification passed: clean Ant jar build in an isolated copy, Java 8 API compilation, all population/reference/pricing/repeat-initialization checks, and rejected-line checks. Independently calculated sample order totals are 90, 758 and 2,720; generated actual sales total 2,916,400. All 11 form XML/pairs/handlers and required library CRCs passed. AGENTS.md, forms, startup configuration and libraries are unchanged. Existing compiler warnings remain. Native NetBeans Designer and interactive GUI checks remain pending; headless model checks do not establish them.

## Batch 6 report viewer

Run Project or the built JAR opens `PricingMainFrame` directly on Most Expensive Products. The Reports button returns to the same viewer and preserves its selected report. Existing login controls and role handlers are retained. One Business is initialized by the frame and shared with the viewer; changing reports never repopulates it.

The selector displays all products (1,500 rows / 3 columns), customers (300 / 2), or suppliers (50 / 5). Amounts use grouping and two decimals without an assumed currency symbol. Product Price means target price; sales use Submitted orders. Loyalty and Top 5 scores display as percentages. The table is scrollable and noneditable; model report ordering is preserved without sorting formatted strings.

**Form-authoring limitation:** native NetBeans could not launch in this environment (macOS launcher returned `kLSNoExecutableErr`; the Unix launcher aborted during native startup). An isolated attempt to use the installed form engine also failed with `HeadlessException`. Consequently `UserInterface/Reports/ReportViewJPanel.java` is an ordinary code-defined Swing panel using BorderLayout and FlowLayout, with no fabricated `.form`. The Reports button is added at runtime outside the original frame's generated sections. Every existing `.form` and generated Java block remains unchanged. This differs from the plan's GUI Builder authoring approach: the new panel and runtime button are not editable in Designer. Native NetBeans/GUI interaction and visual acceptance remain pending for review; XML/component checks do not establish them.

The main-based viewer harness runs on the Swing EDT and checks fixture values, formatting, schema changes, empty reports, repeated selection, noneditability, and component-level CardLayout return. The population harness also exercises the viewer with the actual initialized Business and verifies all displayed rows against report objects plus model nonmutation. No JFrame is constructed in the headless checks.
