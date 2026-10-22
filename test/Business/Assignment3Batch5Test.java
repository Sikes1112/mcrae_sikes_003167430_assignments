package Business;

import Business.Person.Person;
import Business.Profiles.EmployeeProfile;
import Business.Profiles.FacultyProfile;
import Business.Profiles.Profile;
import Business.Profiles.StudentProfile;
import Business.UserAccounts.UserAccount;
import UserInterface.WorkAreas.AdminRole.AdminRoleWorkAreaJPanel;
import UserInterface.WorkAreas.AdminRole.AdministerUserAccountsWorkResp.AdminUserAccount;
import UserInterface.WorkAreas.AdminRole.AdministerUserAccountsWorkResp.ManageUserAccountsJPanel;
import UserInterface.WorkAreas.AdminRole.ManagePersonnelWorkResp.AdministerPersonJPanel;
import UserInterface.WorkAreas.AdminRole.ManagePersonnelWorkResp.ManagePersonsJPanel;
import UserInterface.WorkAreas.AdminRole.ManageStudentWorkResp.ManageStudentsJPanel;
import UserInterface.WorkAreas.StudentRole.StudentSignUpJPanel;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.HeadlessException;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Swing interaction regression checks added during final acceptance testing.
 */
public class Assignment3Batch5Test {

    private static int checks;

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");

        Business business = ConfigureABusiness.initialize();
        verifyReadableProfileTables(business);
        verifyEmployeeHandlers(business);
        verifyStudentHandlers(business);
        verifyAccountEditorHandlers(business);
        verifyRegistrationHandlers(business);

        System.out.println("Assignment 3 Batch 5: " + checks
                + " automated checks passed.");
    }

    private static void verifyReadableProfileTables(Business business)
            throws Exception {
        JPanel cards = new JPanel(new CardLayout());
        ManagePersonsJPanel employees = new ManagePersonsJPanel(
                business, cards);
        JTable employeeTable = getField(
                employees, "EmployeeTable", JTable.class);
        JScrollPane employeeScroll = getField(
                employees, "jScrollPane1", JScrollPane.class);
        check("John Smith".equals(String.valueOf(
                employeeTable.getValueAt(0, 0))),
                "employee table should render the Person name");
        check(employeeScroll.getWidth() >= 700,
                "employee table should provide room for complete contact data");
        check(employeeTable.getColumnModel().getColumn(2)
                .getPreferredWidth() >= 250,
                "employee email column should be readable");

        ManageStudentsJPanel students = new ManageStudentsJPanel(
                business, cards);
        JTable studentTable = getField(
                students, "StudentTable", JTable.class);
        check("Adam Rollen".equals(String.valueOf(
                studentTable.getValueAt(0, 0))),
                "student table should render the Person name");

        ManageUserAccountsJPanel accounts = new ManageUserAccountsJPanel(
                business, cards);
        JTable accountTable = getField(
                accounts, "UserAccountTable", JTable.class);
        JScrollPane accountScroll = getField(
                accounts, "jScrollPane1", JScrollPane.class);
        check(accountScroll.getWidth() >= 700,
                "account table should provide room for both timestamps");
        check(accountTable.getColumnModel().getColumn(2)
                .getPreferredWidth() >= 200
                && accountTable.getColumnModel().getColumn(3)
                        .getPreferredWidth() >= 200,
                "account timestamp columns should be readable");
    }

    private static void verifyEmployeeHandlers(Business business)
            throws Exception {
        JPanel cards = new JPanel(new CardLayout());
        AdminRoleWorkAreaJPanel admin = new AdminRoleWorkAreaJPanel(
                business, null, cards);
        cards.add("Admin", admin);
        findButton(admin, "Manage Employees").doClick();
        ManagePersonsJPanel manager = findComponent(
                cards, ManagePersonsJPanel.class);
        check(manager != null && manager.isVisible(),
                "Manage Employees should open from the Admin work area");

        findButton(manager, "Register Employee >>").doClick();
        AdministerPersonJPanel form = findComponent(
                cards, AdministerPersonJPanel.class);
        check(form != null && form.isVisible(),
                "employee registration form should open");

        int originalCount = business.getEmployeeDirectory()
                .getEmployeeList().size();
        clickExpectingDialog(findButton(form, "Register Employee"));
        check(business.getEmployeeDirectory().getEmployeeList().size()
                == originalCount,
                "blank employee fields should be rejected");

        setText(form, "NameTextField", "QA Employee");
        setText(form, "EmployeeIdTextField", "EMP-QA-500");
        setText(form, "EmailTextField", "qa.employee@university.edu");
        setText(form, "PhoneTextField", "617-555-0500");
        clickExpectingDialog(findButton(form, "Register Employee"));
        check(business.getEmployeeDirectory().getEmployeeList().size()
                == originalCount + 1,
                "employee form should register a complete employee");
        check(tableContains(getField(manager, "EmployeeTable", JTable.class),
                "QA Employee"),
                "employee table should refresh with the registered employee");

        setText(form, "NameTextField", "Duplicate Employee ID");
        setText(form, "EmployeeIdTextField", "EMP-QA-500");
        setText(form, "EmailTextField", "another.employee@university.edu");
        setText(form, "PhoneTextField", "617-555-0501");
        clickExpectingDialog(findButton(form, "Register Employee"));
        check(business.getEmployeeDirectory().getEmployeeList().size()
                == originalCount + 1,
                "duplicate employee IDs should be rejected by the form");

        setText(form, "NameTextField", "Duplicate Employee Email");
        setText(form, "EmployeeIdTextField", "EMP-QA-501");
        setText(form, "EmailTextField", "qa.employee@university.edu");
        setText(form, "PhoneTextField", "617-555-0502");
        clickExpectingDialog(findButton(form, "Register Employee"));
        check(business.getEmployeeDirectory().getEmployeeList().size()
                == originalCount + 1,
                "duplicate employee emails should be rejected by the form");
    }

    private static void verifyStudentHandlers(Business business)
            throws Exception {
        JPanel cards = new JPanel(new CardLayout());
        ManageStudentsJPanel manager = new ManageStudentsJPanel(
                business, cards);
        cards.add("Students", manager);
        int originalCount = business.getStudentDirectory()
                .getStudentList().size();

        clickExpectingDialog(findButton(manager, "Add Student"));
        check(business.getStudentDirectory().getStudentList().size()
                == originalCount,
                "blank student names should be rejected");

        setText(manager, "NameTextField", "QA Student");
        setText(manager, "NuidTextField", "");
        clickExpectingDialog(findButton(manager, "Add Student"));
        StudentProfile student = business.getStudentDirectory()
                .findStudent("QA Student");
        check(student != null && student.getNuid() == null,
                "student form should add a profile without an NUID");

        JTable table = getField(manager, "StudentTable", JTable.class);
        selectStudent(table, student);
        setText(manager, "NameTextField", "QA Student Updated");
        clickExpectingDialog(findButton(manager, "Update Name"));
        check("QA Student Updated".equals(
                student.getPerson().getPersonId()),
                "student update handler should change the linked Person");

        selectStudent(table, student);
        setText(manager, "NuidTextField", "009990500");
        clickExpectingDialog(findButton(manager, "Assign NUID"));
        check("009990500".equals(student.getNuid()),
                "student NUID handler should assign the entered NUID");
        check(tableContains(table, "QA Student Updated")
                && tableContains(table, "009990500"),
                "student table should refresh updated name and NUID values");

        setText(manager, "NameTextField", "Duplicate NUID Student");
        setText(manager, "NuidTextField", "009990500");
        clickExpectingDialog(findButton(manager, "Add Student"));
        check(business.getStudentDirectory().getStudentList().size()
                == originalCount + 1,
                "duplicate NUIDs should be rejected by the form");
    }

    private static void verifyAccountEditorHandlers(Business business)
            throws Exception {
        JPanel cards = new JPanel(new CardLayout());
        ManageUserAccountsJPanel manager = new ManageUserAccountsJPanel(
                business, cards);
        cards.add("Accounts", manager);
        int originalCount = business.getUserAccountDirectory()
                .getUserAccountList().size();

        EmployeeProfile adminProfile = business.getEmployeeDirectory()
                .newEmployeeProfile(business.getPersonDirectory().newPerson(
                        "QA Admin", "qa.admin@university.edu",
                        "617-555-0510"), "EMP-QA-510");
        FacultyProfile facultyProfile = business.getFacultyDirectory()
                .newFacultyProfile(business.getPersonDirectory()
                        .newPerson("QA Faculty"));
        StudentProfile studentProfile = business.getStudentDirectory()
                .newStudentProfile(business.getPersonDirectory()
                        .newPerson("QA Account Student"));

        UserAccount adminAccount = createAccountThroughPanel(business,
                manager, cards, adminProfile, "qaadmin", "adminpass");
        UserAccount facultyAccount = createAccountThroughPanel(business,
                manager, cards, facultyProfile, "qafaculty", "facultypass");
        UserAccount studentAccount = createAccountThroughPanel(business,
                manager, cards, studentProfile, "qastudent", "studentpass");
        check(business.getUserAccountDirectory().getUserAccountList().size()
                == originalCount + 3,
                "account editor should create Admin, Faculty, and Student accounts");
        check("Admin".equals(adminAccount.getRole())
                && "Faculty".equals(facultyAccount.getRole())
                && "Student".equals(studentAccount.getRole()),
                "account editor should retain Profile-based role assignment");

        AdminUserAccount blankEditor = new AdminUserAccount(
                business, null, cards, manager);
        clickExpectingDialog(findButton(blankEditor, "Create Account"));
        check(business.getUserAccountDirectory().getUserAccountList().size()
                == originalCount + 3,
                "missing account credentials should be rejected");

        StudentProfile duplicateUsernameProfile = business
                .getStudentDirectory().newStudentProfile(
                        business.getPersonDirectory()
                                .newPerson("Duplicate Username Profile"));
        AdminUserAccount duplicateEditor = new AdminUserAccount(
                business, null, cards, manager);
        setAccountFields(duplicateEditor, duplicateUsernameProfile,
                "QAADMIN", "differentpass");
        clickExpectingDialog(findButton(duplicateEditor, "Create Account"));
        check(business.getUserAccountDirectory()
                .findUserAccountForProfile(duplicateUsernameProfile) == null,
                "duplicate usernames should be rejected across roles");

        AdminUserAccount duplicateProfileEditor = new AdminUserAccount(
                business, null, cards, manager);
        setAccountFields(duplicateProfileEditor, adminProfile,
                "anotheradmin", "differentpass");
        clickExpectingDialog(findButton(
                duplicateProfileEditor, "Create Account"));
        check(business.getUserAccountDirectory()
                .findUserAccountByUsername("anotheradmin") == null,
                "duplicate profile assignments should be rejected");

        StudentProfile replacementProfile = business.getStudentDirectory()
                .newStudentProfile(business.getPersonDirectory()
                        .newPerson("Replacement Account Student"));
        LocalDateTime previousUpdate = studentAccount.getLastUpdatedAt();
        Thread.sleep(5L);
        AdminUserAccount updateEditor = new AdminUserAccount(
                business, studentAccount, cards, manager);
        setAccountFields(updateEditor, replacementProfile,
                "qastudent.updated", "newstudentpass");
        clickExpectingDialog(findButton(updateEditor, "Update Account"));
        check(studentAccount.getAssociatedPersonProfile()
                == replacementProfile,
                "account editor should reassign an available Profile");
        check(studentAccount.getLastUpdatedAt().isAfter(previousUpdate),
                "account editor should advance the update timestamp");
        check(business.getUserAccountDirectory().AuthenticateUser(
                "qastudent", "studentpass") == null,
                "old account credentials should stop working after update");
        check(business.getUserAccountDirectory().AuthenticateUser(
                "qastudent.updated", "newstudentpass") == studentAccount,
                "updated account credentials should authenticate");

        check(business.getUserAccountDirectory()
                .deleteUserAccount(facultyAccount),
                "account directory should delete the selected account");
        check(business.getUserAccountDirectory().AuthenticateUser(
                "qafaculty", "facultypass") == null,
                "deleted accounts should not authenticate");
    }

    private static void verifyRegistrationHandlers(Business business)
            throws Exception {
        JPanel cards = new JPanel(new CardLayout());
        final boolean[] returned = new boolean[]{false};
        StudentSignUpJPanel signUp = new StudentSignUpJPanel(
                business, cards, new Runnable() {
                    @Override
                    public void run() {
                        returned[0] = true;
                    }
                });

        clickExpectingDialog(findButton(signUp, "Create Account"));
        check(business.getUserAccountDirectory()
                .findUserAccountByUsername("qasignup") == null,
                "blank public registration should be rejected");

        setText(signUp, "nameTextField", "QA Registered Student");
        setText(signUp, "usernameTextField", "qasignup");
        setPassword(signUp, "passwordField", "studentpass");
        setPassword(signUp, "confirmPasswordField", "differentpass");
        clickExpectingDialog(findButton(signUp, "Create Account"));
        check(business.getUserAccountDirectory()
                .findUserAccountByUsername("qasignup") == null,
                "mismatched registration passwords should be rejected");

        setPassword(signUp, "confirmPasswordField", "studentpass");
        clickExpectingDialog(findButton(signUp, "Create Account"));
        UserAccount registered = business.getUserAccountDirectory()
                .findUserAccountByUsername("qasignup");
        check(registered != null && registered.getAssociatedPersonProfile()
                instanceof StudentProfile,
                "public registration should create only a StudentProfile account");
        check(!returned[0],
                "headless dialog interruption should occur before navigation callback");

        StudentSignUpJPanel duplicateSignUp = new StudentSignUpJPanel(
                business, cards, new Runnable() {
                    @Override
                    public void run() {
                    }
                });
        setText(duplicateSignUp, "nameTextField", "Duplicate Signup");
        setText(duplicateSignUp, "usernameTextField", "QASIGNUP");
        setPassword(duplicateSignUp, "passwordField", "studentpass");
        setPassword(duplicateSignUp, "confirmPasswordField", "studentpass");
        int studentCount = business.getStudentDirectory()
                .getStudentList().size();
        clickExpectingDialog(findButton(
                duplicateSignUp, "Create Account"));
        check(business.getStudentDirectory().getStudentList().size()
                == studentCount,
                "duplicate public usernames should not create orphan profiles");
    }

    private static UserAccount createAccountThroughPanel(Business business,
            ManageUserAccountsJPanel manager, JPanel cards, Profile profile,
            String username, String password) throws Exception {
        AdminUserAccount editor = new AdminUserAccount(
                business, null, cards, manager);
        setAccountFields(editor, profile, username, password);
        clickExpectingDialog(findButton(editor, "Create Account"));
        UserAccount account = business.getUserAccountDirectory()
                .findUserAccountByUsername(username);
        check(account != null,
                "account editor should save " + username);
        return account;
    }

    private static void setAccountFields(AdminUserAccount editor,
            Profile profile, String username, String password)
            throws Exception {
        JTextField usernameField = getField(
                editor, "UserNameTextField", JTextField.class);
        JPasswordField passwordField = getField(
                editor, "PasswordField", JPasswordField.class);
        JComboBox<?> profileCombo = getField(
                editor, "ProfileComboBox", JComboBox.class);
        usernameField.setText(username);
        passwordField.setText(password);
        profileCombo.setSelectedItem(profile);
    }

    private static void selectStudent(JTable table, StudentProfile student) {
        for (int row = 0; row < table.getRowCount(); row++) {
            if (table.getValueAt(row, 0) == student) {
                table.setRowSelectionInterval(row, row);
                MouseEvent event = new MouseEvent(table,
                        MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(),
                        0, 5, 5, 1, false);
                for (MouseListener listener : table.getMouseListeners()) {
                    listener.mousePressed(event);
                }
                return;
            }
        }
        throw new AssertionError("student row was not found");
    }

    private static void clickExpectingDialog(JButton button) {
        boolean dialogAttempted = false;
        try {
            button.doClick();
        } catch (HeadlessException exception) {
            dialogAttempted = true;
        }
        check(dialogAttempted,
                "the action should provide a success or error message");
    }

    private static void setText(Object panel, String fieldName, String value)
            throws Exception {
        getField(panel, fieldName, JTextField.class).setText(value);
    }

    private static void setPassword(Object panel, String fieldName,
            String value) throws Exception {
        getField(panel, fieldName, JPasswordField.class).setText(value);
    }

    private static boolean tableContains(JTable table, String value) {
        for (int row = 0; row < table.getRowCount(); row++) {
            for (int column = 0; column < table.getColumnCount(); column++) {
                if (value.equals(String.valueOf(
                        table.getValueAt(row, column)))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static JButton findButton(Container container, String text) {
        JButton button = findButtonOrNull(container, text);
        if (button == null) {
            throw new AssertionError("button not found: " + text);
        }
        return button;
    }

    private static JButton findButtonOrNull(Container container,
            String text) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton
                    && text.equals(((JButton) component).getText())) {
                return (JButton) component;
            }
            if (component instanceof Container) {
                JButton found = findButtonOrNull(
                        (Container) component, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static <T extends Component> T findComponent(
            Container container, Class<T> componentType) {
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

    private static <T> T getField(Object object, String fieldName,
            Class<T> fieldType) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return fieldType.cast(field.get(object));
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
