# Assignment 3 UI Control Audit (Pre-Correction)

Audit baseline: branch `assignment3`, commit `1abe51d8`.

Classification key:

- **A** — required and functional
- **B** — allowed placeholder
- **C** — required but incomplete
- **D** — broken or misleading
- **E** — navigation problem

The inventory below records the behavior before the final UI/navigation corrections. "Back path" identifies the screen reached from a secondary screen, or `N/A` for a top-level screen/action.

| Form / location | Button label | Current behavior | Requirement / placeholder status | Destination and back path | Class |
|---|---|---|---|---|---|
| `ProfileWorkAreaMainFrame`, login sidebar | Login | Validates credentials and opens the Admin, Faculty, or Student work area for the authenticated profile. Enter in the password field invokes the same action. | Required | Correct role work area; top-level, so no Back button is appropriate. | A |
| `ProfileWorkAreaMainFrame`, login sidebar | Student Sign Up | Opens the student registration form. | Required | Student Sign Up; its Back button returns to Welcome/Login. | A |
| `AdminRoleWorkAreaJPanel`, upper left | Administer User Accounts | Opens the account list/editor workflow. | Required | Manage User Accounts; list Back returns to Admin. | A |
| `AdminRoleWorkAreaJPanel`, middle left | Manage Faculty | Displays that faculty management is outside this assignment. | Not required by Assignment 3; safe informational placeholder. | No child screen; no Back needed. | B |
| `AdminRoleWorkAreaJPanel`, upper right | Manage Employees | Opens the registered-employee list. | Required | Registered Employees; Back returns to Admin. | A |
| `AdminRoleWorkAreaJPanel`, lower center | My Profile | Opens the authenticated administrator's name, employee ID, email, and phone. | Required | My Admin Profile; Back returns to Admin. | A |
| `AdminRoleWorkAreaJPanel`, middle right | Manage Students | Opens student add/update/NUID/delete management. | Required | Manage Students; Back returns to Admin. | A |
| `AdminProfileJPanel`, lower left | Back | Removes the profile card and returns to the Admin work area. | Required navigation. | Correct parent: Admin. | A |
| `ManageUserAccountsJPanel`, lower left | << Back | Removes the account-list card and returns to Admin. | Required navigation. | Correct parent: Admin. | A |
| `ManageUserAccountsJPanel`, lower middle-left | Delete Selected | Confirms, then deletes the selected user account and refreshes the table. | Required | Remains on refreshed account list. | A |
| `ManageUserAccountsJPanel`, lower middle | Create Account | Opens an empty account editor. | Required | Create User Account; editor return goes to account list. | A |
| `ManageUserAccountsJPanel`, lower right | Edit Selected | Requires a selected row, then opens that account in the editor. | Required | Update User Account; editor return goes to account list. | A |
| `AdminUserAccount`, lower right | Create Account / Update Account | Validates username, password, and profile; creates or updates the account; role follows the associated profile; returns to the list after save. | Required | Correct parent: Manage User Accounts. | A |
| `AdminUserAccount`, lower left | << Back | Exits without saving and returns to the account list, but the label does not identify the required Cancel behavior. | Required unsaved exit. | Correct parent, misleading label. | E |
| `ManagePersonsJPanel`, lower left | << Back | Removes the employee-list card and returns to Admin. | Required navigation. | Correct parent: Admin. | A |
| `ManagePersonsJPanel`, lower right | Register Employee >> | Opens the employee registration form. | Required | Register Employee; form return goes to employee list. | A |
| `AdministerPersonJPanel`, lower left | << Back | Exits without saving and returns to the employee list, but the label does not identify the required Cancel behavior. | Required unsaved exit. | Correct parent, misleading label. | E |
| `AdministerPersonJPanel`, lower right | Register Employee | Validates required data and uniqueness, creates the person/employee profile, and refreshes the list. | Required | Remains on the form after save; Back currently exits. | A |
| `ManageStudentsJPanel`, lower left | << Back | Removes the student manager card and returns to Admin. | Required navigation. | Correct parent: Admin. | A |
| `ManageStudentsJPanel`, form action column | Add Student | Validates name and optional unique NUID, then creates the student profile. | Required | Remains on refreshed student manager. | A |
| `ManageStudentsJPanel`, form action column | Update Name | Requires a selection and updates the linked person's name. | Required | Remains on refreshed student manager. | A |
| `ManageStudentsJPanel`, form action column | Assign NUID | Requires a selection and unique NUID, then assigns it once. | Required | Remains on refreshed student manager. | A |
| `ManageStudentsJPanel`, form action column | Delete Student | Confirms, then deletes the profile, linked account, and person. | Required | Remains on refreshed student manager. | A |
| `FacultyWorkAreaJPanel`, upper left | Manage Courses | Shows an allowed placeholder, but its message refers to a later assignment batch. | Allowed placeholder. | No child screen; message is development-oriented. | D |
| `FacultyWorkAreaJPanel`, upper right | Manage Students Profiles | Shows an allowed placeholder, but its message refers to a later assignment batch. | Allowed placeholder. | No child screen; message is development-oriented. | D |
| `FacultyWorkAreaJPanel`, lower left | My Profile | Shows an allowed placeholder, but its message refers to a later assignment batch. | Allowed placeholder for functionality beyond faculty access. | No child screen; message is development-oriented. | D |
| `FacultyWorkAreaJPanel`, lower right | Performance Reports | Shows an allowed placeholder, but its message refers to a later assignment batch. | Allowed placeholder. | No child screen; message is development-oriented. | D |
| `StudentWorkAreaJPanel`, upper left | Course Work | Shows an allowed placeholder, but its message refers to a later assignment batch. | Allowed placeholder. | No child screen; message is development-oriented. | D |
| `StudentWorkAreaJPanel`, middle left | My Profile | Opens the required student profile, but removes the parent card instead of pushing a child card. | Required | Profile opens; Back reconstructs a new portal rather than returning to the existing parent. | E |
| `StudentWorkAreaJPanel`, middle right | Graduation Audit | Shows an allowed placeholder, but its message refers to a later assignment batch. | Allowed placeholder. | No child screen; message is development-oriented. | D |
| `StudentWorkAreaJPanel`, upper right | Registration | Shows an allowed placeholder, but its message refers to a later assignment batch. | Allowed placeholder. | No child screen; message is development-oriented. | D |
| `StudentWorkAreaJPanel`, lower left | Transcript | Shows an allowed placeholder, but its message refers to a later assignment batch. | Allowed placeholder. | No child screen; message is development-oriented. | D |
| `StudentProfileJPanel`, lower left | Back | Replaces the entire card stack with a newly constructed Student portal. | Required navigation. | Visually returns to Student, but discards the actual parent card. | E |
| `StudentSignUpJPanel`, lower left | Create Account | Validates all fields, matching passwords, and unique username; creates a Student profile/account; returns to Login after success. | Required | Correct destination: Welcome/Login. | A |
| `StudentSignUpJPanel`, lower right | Back to Login | Returns to Welcome/Login without creating an account. | Required cancel/back behavior. | Correct destination; unsaved input is discarded as expected. | A |

## Corrections authorized by this audit

1. Preserve the existing Student portal card while opening My Profile, and make profile Back remove only the profile card.
2. Relabel the two unsaved form exits as **Cancel** while retaining their no-save behavior.
3. Replace development-batch placeholder text with an accurate statement that the feature is not included in this assignment.
4. Use a descriptive card name for Manage User Accounts and add regression coverage for navigation/card-stack behavior and placeholder wording.

