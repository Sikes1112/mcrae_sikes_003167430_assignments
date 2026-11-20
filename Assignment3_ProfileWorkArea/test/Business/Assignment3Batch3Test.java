package Business;

import Business.Person.Person;
import Business.Profiles.EmployeeProfile;
import Business.Profiles.FacultyProfile;
import Business.Profiles.Profile;
import Business.Profiles.StudentProfile;
import Business.UserAccounts.UserAccount;
import Business.UserAccounts.UserAccountDirectory;
import UserInterface.WorkAreas.AdminRole.AdministerUserAccountsWorkResp.AdminUserAccount;
import UserInterface.WorkAreas.AdminRole.AdministerUserAccountsWorkResp.ManageUserAccountsJPanel;
import UserInterface.WorkAreas.StudentRole.StudentSignUpJPanel;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDateTime;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;

/**
 * Focused regression harness for Assignment 3 Batch 3.
 */
public class Assignment3Batch3Test {

    private static int checks;

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");

        Business business = ConfigureABusiness.initialize();
        UserAccountDirectory accounts = business.getUserAccountDirectory();
        int originalAccountCount = accounts.getUserAccountList().size();

        verifyExistingAuthentication(accounts);

        EmployeeProfile adminProfile = createAdminProfile(business);
        FacultyProfile facultyProfile = createFacultyProfile(business);
        StudentProfile studentProfile = createStudentProfile(
                business, "Batch Three Student");
        StudentProfile replacementStudent = createStudentProfile(
                business, "Replacement Student");

        UserAccount adminAccount = accounts.newUserAccount(
                adminProfile, "batch3admin", "adminpass");
        UserAccount facultyAccount = accounts.newUserAccount(
                facultyProfile, "batch3faculty", "facultypass");
        UserAccount studentAccount = accounts.newUserAccount(
                studentProfile, "batch3student", "studentpass");

        check(accounts.getUserAccountList().size()
                == originalAccountCount + 3,
                "Admin should be able to create user accounts");
        check("Admin".equals(adminAccount.getRole()),
                "EmployeeProfile should assign the Admin role");
        check("Faculty".equals(facultyAccount.getRole()),
                "FacultyProfile should assign the Faculty role");
        check("Student".equals(studentAccount.getRole()),
                "StudentProfile should assign the Student role");
        check(adminAccount.getLastLoginAt() == null,
                "a new account should show no login activity");
        check(adminAccount.getCreatedAt() != null
                && adminAccount.getLastUpdatedAt() != null,
                "new account timestamps should be recorded");

        expectIllegalArgument(new Runnable() {
            @Override
            public void run() {
                accounts.newUserAccount(replacementStudent,
                        "BATCH3ADMIN", "anotherpass");
            }
        }, "duplicate usernames should be rejected case-insensitively");
        expectIllegalArgument(new Runnable() {
            @Override
            public void run() {
                accounts.newUserAccount(replacementStudent, "", "password");
            }
        }, "blank usernames should be rejected");
        expectIllegalArgument(new Runnable() {
            @Override
            public void run() {
                accounts.newUserAccount(replacementStudent, "otheruser", "");
            }
        }, "blank passwords should be rejected");

        check(accounts.AuthenticateUser("batch3admin", "wrong") == null,
                "invalid credentials should not authenticate");
        check(adminAccount.getLastLoginAt() == null,
                "failed authentication should not record activity");
        check(accounts.AuthenticateUser("batch3admin", "adminpass")
                == adminAccount,
                "new account credentials should authenticate");
        check(adminAccount.getLastLoginAt() != null,
                "successful login should record last activity");

        LocalDateTime previousUpdate = studentAccount.getLastUpdatedAt();
        Thread.sleep(5L);
        accounts.updateUserAccount(studentAccount, replacementStudent,
                "student.updated", "newstudentpass");
        check(studentAccount.getAssociatedPersonProfile()
                == replacementStudent,
                "account update should use the selected Profile object");
        check("student.updated".equals(
                studentAccount.getUserLoginName()),
                "account update should change the username");
        check(studentAccount.getLastUpdatedAt().isAfter(previousUpdate),
                "account update should advance the update timestamp");
        check(accounts.AuthenticateUser("batch3student", "studentpass")
                == null,
                "old credentials should stop working after an update");
        check(accounts.AuthenticateUser("student.updated",
                "newstudentpass") == studentAccount,
                "updated credentials should authenticate");

        expectIllegalArgument(new Runnable() {
            @Override
            public void run() {
                accounts.updateUserAccount(studentAccount, studentProfile,
                        "batch3admin", "password");
            }
        }, "updates should not allow a duplicate username");
        check("student.updated".equals(
                studentAccount.getUserLoginName()),
                "rejected updates should preserve the current username");

        check(accounts.AuthenticateUser("batch3faculty", "facultypass")
                == facultyAccount,
                "new Faculty account should authenticate before deletion");
        check(accounts.deleteUserAccount(facultyAccount),
                "Admin should be able to delete an account");
        check(!facultyAccount.isActive(),
                "deleted accounts should be inactive");
        check(accounts.findUserAccountByUsername("batch3faculty") == null,
                "deleted accounts should leave the directory");
        check(accounts.AuthenticateUser("batch3faculty", "facultypass")
                == null,
                "deleted accounts should no longer authenticate");

        verifyStudentRegistrationRegression(business);
        verifyAccountPanels(business);

        System.out.println("Assignment 3 Batch 3: " + checks
                + " automated checks passed.");
    }

    private static void verifyExistingAuthentication(
            UserAccountDirectory accounts) {
        UserAccount admin = accounts.AuthenticateUser("admin", "****");
        UserAccount faculty = accounts.AuthenticateUser(
                "faculty", "faculty123");
        UserAccount student = accounts.AuthenticateUser("adam", "****");
        check(admin != null && "Admin".equals(admin.getRole()),
                "existing Admin authentication should still work");
        check(faculty != null && "Faculty".equals(faculty.getRole()),
                "existing Faculty authentication should still work");
        check(student != null && "Student".equals(student.getRole()),
                "existing Student authentication should still work");
    }

    private static EmployeeProfile createAdminProfile(Business business) {
        Person person = business.getPersonDirectory().newPerson(
                "Batch Three Admin", "batch3.admin@university.edu",
                "617-555-0300");
        return business.getEmployeeDirectory().newEmployeeProfile(
                person, "EMP-300");
    }

    private static FacultyProfile createFacultyProfile(Business business) {
        Person person = business.getPersonDirectory()
                .newPerson("Batch Three Faculty");
        return business.getFacultyDirectory().newFacultyProfile(person);
    }

    private static StudentProfile createStudentProfile(Business business,
            String name) {
        Person person = business.getPersonDirectory().newPerson(name);
        return business.getStudentDirectory().newStudentProfile(person);
    }

    private static void verifyStudentRegistrationRegression(
            Business business) {
        Person person = business.getPersonDirectory()
                .newPerson("Self Registered Batch Three Student");
        StudentProfile profile = business.getStudentDirectory()
                .newStudentProfile(person);
        UserAccount account = business.getUserAccountDirectory()
                .newUserAccount(profile, "batch3signup", "welcomepass");
        check(business.getUserAccountDirectory().AuthenticateUser(
                "batch3signup", "welcomepass") == account,
                "Student self-registration model flow should still work");

        JPanel cards = new JPanel(new java.awt.CardLayout());
        StudentSignUpJPanel signUpPanel = new StudentSignUpJPanel(
                business, cards, new Runnable() {
                    @Override
                    public void run() {
                    }
                });
        check(countComponents(signUpPanel, JPasswordField.class) == 2,
                "Student sign-up passwords should remain masked");
    }

    private static void verifyAccountPanels(Business business) {
        JPanel cards = new JPanel(new java.awt.CardLayout());
        StudentProfile neverLoggedInProfile = createStudentProfile(
                business, "Never Logged In Student");
        UserAccount neverLoggedInAccount = business.getUserAccountDirectory()
                .newUserAccount(neverLoggedInProfile,
                        "neverloggedin", "password");
        ManageUserAccountsJPanel manager = new ManageUserAccountsJPanel(
                business, cards);
        JTable table = findComponent(manager, JTable.class);
        check(table != null, "account manager should contain a table");
        check(table.getRowCount()
                == business.getUserAccountDirectory()
                        .getUserAccountList().size(),
                "account table should display every current account");
        check(table.getColumnCount() == 4,
                "account table should have four required columns");
        check("Username".equals(table.getColumnName(0))
                && "Role".equals(table.getColumnName(1))
                && "Last Activity".equals(table.getColumnName(2))
                && "Last Updated".equals(table.getColumnName(3)),
                "account table should display the required headings");
        int neverLoggedInRow = findAccountRow(table, neverLoggedInAccount);
        check(neverLoggedInRow >= 0,
                "table values should correspond to the correct account");
        check("Student".equals(table.getValueAt(neverLoggedInRow, 1)),
                "table should show the account profile role");
        check("Never".equals(table.getValueAt(neverLoggedInRow, 2)),
                "table should clearly identify accounts that never logged in");
        check(!"Never".equals(table.getValueAt(neverLoggedInRow, 3)),
                "table should show the account update timestamp");
        for (int column = 0; column < table.getColumnCount(); column++) {
            check(!table.getColumnName(column).toLowerCase()
                    .contains("password"),
                    "account table must not expose passwords");
        }
        check(hasButton(manager, "Create Account")
                && hasButton(manager, "Edit Selected")
                && hasButton(manager, "Delete Selected"),
                "account manager should expose create, edit, and delete actions");

        AdminUserAccount editor = new AdminUserAccount(
                business, null, cards, manager);
        check(countComponents(editor, JPasswordField.class) == 1,
                "Admin account password entry should be masked");
        JComboBox<?> profileCombo = findComponent(editor, JComboBox.class);
        check(profileCombo != null && profileCombo.getItemCount() > 0,
                "account editor should list available profiles");
        for (int index = 0; index < profileCombo.getItemCount(); index++) {
            check(profileCombo.getItemAt(index) instanceof Profile,
                    "role assignment must use actual Profile objects");
        }
    }

    private static int findAccountRow(JTable table, UserAccount account) {
        for (int row = 0; row < table.getRowCount(); row++) {
            if (table.getValueAt(row, 0) == account) {
                return row;
            }
        }
        return -1;
    }

    private static void expectIllegalArgument(Runnable action,
            String message) {
        boolean rejected = false;
        try {
            action.run();
        } catch (IllegalArgumentException exception) {
            rejected = true;
        }
        check(rejected, message);
    }

    private static boolean hasButton(Container container, String text) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton
                    && text.equals(((JButton) component).getText())) {
                return true;
            }
            if (component instanceof Container
                    && hasButton((Container) component, text)) {
                return true;
            }
        }
        return false;
    }

    private static int countComponents(Container container,
            Class<?> componentType) {
        int count = 0;
        for (Component component : container.getComponents()) {
            if (componentType.isInstance(component)) {
                count++;
            }
            if (component instanceof Container) {
                count += countComponents((Container) component, componentType);
            }
        }
        return count;
    }

    private static <T extends Component> T findComponent(Container container,
            Class<T> componentType) {
        for (Component component : container.getComponents()) {
            if (componentType.isInstance(component)) {
                return componentType.cast(component);
            }
            if (component instanceof Container) {
                T found = findComponent((Container) component, componentType);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
