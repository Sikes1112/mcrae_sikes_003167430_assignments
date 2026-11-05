# Assignment 4 — Pricing Model Report Viewer

Open this folder in NetBeans as a Java Ant project. It uses the instructor's RangePricing model, bundled libraries, and Java source/target 1.8. Assignments 1–3 are not runtime dependencies.

## Build and run

Use **Clean and Build**, then **Run Project**. The configured entry point is `UserInterface.Main.PricingMainFrame`. It opens Most Expensive Products immediately. Choose another report in the Report selector. The Reports button returns to the same viewer; the original login controls and role handlers remain available.

From this project directory:

```sh
ant clean jar
java -jar dist/RangePricingApplication.jar
```

On this workstation, Ant is also available at `/Applications/NetBeans/Apache NetBeans 16.app/Contents/Resources/NetBeans/netbeans/extide/ant/bin/ant`. AbsoluteLayout and CopyLibs are bundled under `lib/`. Generated `build/`, `dist/`, and private NetBeans settings are ignored.

## Reports and data

- **Most Expensive Products:** all 1,500 products, ordered by descending catalog target price. Floor/ceiling prices are bounds, and actual selling prices belong to order lines.
- **Most Valuable Customers:** all 300 customers, ordered by actual sales from Submitted orders. Each line contributes actual selling price × quantity. Ties retain directory order.
- **Supplier Report:** all 50 suppliers in directory order, including 20 without products. Total Sales includes only that supplier's products in Submitted orders. Loyalty is distinct purchasing customers / all customers. Average Spending is supplier sales / purchasing customers. Top 5 Sales Score is spending by that supplier's five largest purchasers / its total sales. Zero denominators produce zero; a genuine zero-price purchase still counts for loyalty.

Amounts display two decimals and grouping without an assumed currency symbol. Loyalty and Top 5 scores display as percentages; underlying ratios remain unrounded. Tables are scrollable and noneditable. Selecting a report replaces its rows/columns and returns to the first row.

One fresh Business contains 50 suppliers, the first 30 with 50 products each, 300 customers, 600 Submitted orders, and 3,300 order lines. Customer and supplier sales both reconcile to 2,916,400. Selecting reports does not regenerate data. The separate instructor console/market demo is retained as reference and is not the project launcher.

## Focused checks

With a JDK supporting `--release 8`, compile and run the four main-based harnesses in temporary directories:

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
java -Djava.awt.headless=true -cp "$a4_check_dir/classes:$a4_check_dir/tests:lib/absolutelayout/AbsoluteLayout.jar" UserInterface.Main.NavigationAcceptanceTest
```

These check independent calculation fixtures, population, references, status exclusions, report ordering, reconciliation, table contents, switching, desktop layout, scrolling, and model preservation. No extra testing framework is required. Preserve the user-provided AGENTS.md unchanged.

## Navigation (Batch 8)

The frame is the host; its login controls and Reports button remain in the sidebar. Reports is the initial/root screen, so Back is hidden and disabled there. Entering Reports from another screen enables `<< Back` to that exact screen. Report choices are views in the same panel, not Back destinations. Report selection is retained. Repeated login for the same profile reuses its workspace; changing profiles replaces the workspace cards without rebuilding the Business.

| Reachable screen / route | Return path |
|---|---|
| Initial Report Viewer | No previous screen; no Back |
| Sales login → Sales workspace | Sidebar Reports; Performance Reports also opens the viewer, whose Back restores Sales |
| Sales → Serve Customers (valid customer) → ProcessOrder | Existing Cancel or Submit returns to Sales; Reports/Back can temporarily leave and restore the editor |
| Sales → Review Order Status History → ManageSalesPersonOrders | Existing `<< Back` → Sales |
| Marketing login → Marketing workspace | Sidebar Reports or Performance Reports; viewer Back restores Marketing |
| Marketing → Manage Markets → ManageTheBusinessJPanel | Existing `<< Back` → Marketing |
| ManageTheBusinessJPanel → Next → ManageBusinessDetail1 | Existing `<< Back` → ManageTheBusinessJPanel |
| Marketing → Manage Channels → ManageSuppliersJPanel | Existing `<< Back` → Marketing |
| ManageSuppliersJPanel → select product → Next → ManageProductPerformanceDetail | Existing `<< Back` → ManageSuppliersJPanel |

The Markets/Channels button labels and their legacy placeholder destinations above are instructor-provided; this batch does not implement market/channel management. Manage Profile, Review Comission, Manage Prices, and the order-history Next button have no implemented destination and are disabled with explanatory tooltips. Performance Reports buttons now open the completed viewer instead of clearing the card area. Invalid customer/product selections stay on the parent screen.

BusinessManagerWorkAreaJPanel has no seeded Admin login, and ManageProductPerformanceDetail1 has no caller: neither is reachable in the supplied startup flow, and neither was changed. No Logout/Return screen exists. Other instructor placeholders, including Add2 and the unpopulated legacy order-history table, remain outside the navigation correction.

Existing child Back buttons now target a retained parent directly, rather than cycling unrelated cards. Open child panels are reused; closed children are removed. Merely opening/leaving the order editor does not register an order. The first explicit Add creates it; explicit Cancel/Submit still update its status and return. Pure navigation leaves the 600 orders and sales of 2,916,400 unchanged.

## Verification limitations

The viewer is a code-defined Swing JPanel; it has no `.form` and is not editable in NetBeans Designer. The Reports button is added outside the original frame's generated code. All 11 original instructor form pairs and generated blocks are preserved.

Clean Ant compilation, Java 8 API checks, automated acceptance, and offscreen Swing rendering are verified. **Manual native GUI acceptance is still pending.** NetBeans' macOS launcher currently returns `kLSNoExecutableErr`; earlier native startup and headless form-engine attempts also failed. Offscreen images do not prove JFrame launch, mouse/keyboard navigation, native window resizing, or original-form Designer loading. Those checks must be completed on a working desktop before final submission review.
