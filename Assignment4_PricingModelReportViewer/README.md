# Assignment 4 — Pricing Model Report Viewer

## Batch 1 foundation

This self-contained NetBeans Ant project copies the instructor-provided RangePricingApplication CodeExample. Packages, model/sample-data logic, Java sources and Swing forms are preserved. The configured main class is UserInterface.Main.PricingMainFrame, the existing Swing login window. Required Assignment 4 data population and reporting are later batches and are not implemented here. The instructor's existing sample-order reference defect is unchanged.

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
