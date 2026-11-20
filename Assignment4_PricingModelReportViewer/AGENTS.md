# INFO 5100 — Assignment 4 Coding Instructions

## Scope and objective

These instructions apply to development, testing, and verification of `Assignment4_PricingModelReportViewer/`.

The objective is to complete INFO 5100 Assignment 4 using the simple Java programming practices established in previous coursework and the existing instructor-provided skeleton.

This is an introductory Java/Swing programming assignment, not a production software engineering project.

**Correctness, instructor alignment, simplicity, and readability take priority over engineering sophistication.**

## Required source references

Before implementing functionality, consult the relevant evidence in:

`/Users/sikesmcrae/INFO5100/Assignment4_Materials/audit/01_Previous_Coursework_Audit.md`

`/Users/sikesmcrae/INFO5100/Assignment4_Materials/audit/02_Skeleton_Code_Audit.md`

`/Users/sikesmcrae/INFO5100/Assignment4_Materials/planning/01_Implementation_Architecture_and_Decisions.md`

`/Users/sikesmcrae/INFO5100/Assignment4_Materials/planning/02_Implementation_Sequence.md`

Inspect the relevant historical Java source files when needed. Do not rely solely on summaries when a specific coding pattern matters.

## Mandatory implementation practices

- Reuse the instructor's existing model, directories, relationships, classes, and methods wherever appropriate.
- Prefer ordinary Java classes, ArrayLists, simple loops, conditionals, constructors, getters/setters, and direct object references.
- Follow the established Swing conventions: JPanel, JFrame, CardLayout, JTable, DefaultTableModel, and straightforward action listeners.
- Preserve NetBeans `.java` / `.form` compatibility and avoid manually rewriting generated GUI Builder code.
- Avoid unnecessary interfaces, service layers, dependency injection, design patterns, frameworks, reflection, streams, generic reporting engines, and architectural rewrites.
- Implement only functionality required by the assignment or necessary for its correct operation.
- Prefer the simplest correct implementation consistent with actual previous coursework examples. Do not sacrifice correctness just to minimize code.

## Before changing code

Identify the assignment requirement being addressed and the relevant instructor or previous-coursework pattern.

Examine existing classes before creating new ones.

If an existing class or method can satisfy the requirement with a small, understandable change, prefer that over adding a new abstraction.

Introduce new classes where explicitly required by the assignment, such as `SupplierReport` and `SupplierSummary`, or where genuinely necessary.

## Batch boundaries

Follow the approved seven-batch implementation plan.

Implement only the batch explicitly authorized in the current prompt.

Do not advance automatically to another batch.

Preserve Assignments 1–3 and all pre-existing unrelated working-tree modifications.

## Verification and simplicity review

Before completing each implementation batch, verify the affected behavior and review the changes for unnecessary complexity.

In the final batch report, identify the previous coursework or instructor patterns used, explain any significant new classes or methods, and disclose any justified deviations from the established coding style.

Use focused tests and independent calculation checks where appropriate. Avoid excessive testing infrastructure.

Do not claim native NetBeans Designer or interactive GUI verification succeeded unless actually performed.

## Final principle

**Write this application as a student applying the Java techniques taught in INFO 5100, using the instructor's provided code—not as an engineer designing a new enterprise application.**