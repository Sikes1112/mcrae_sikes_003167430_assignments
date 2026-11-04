package Business;

import Business.Person.Person;
import Business.Profiles.EmployeeProfile;
import Business.Profiles.FacultyProfile;
import Business.Profiles.Profile;
import Business.Profiles.StudentProfile;
import Business.UserAccounts.UserAccount;
import UserInterface.WorkAreas.AdminRole.AdminProfileJPanel;
import UserInterface.WorkAreas.AdminRole.AdminRoleWorkAreaJPanel;
import UserInterface.WorkAreas.AdminRole.ManagePersonnelWorkResp.ManagePersonsJPanel;
import UserInterface.WorkAreas.FacultyRole.FacultyWorkAreaJPanel;
import UserInterface.WorkAreas.StudentRole.StudentProfileJPanel;
import UserInterface.WorkAreas.StudentRole.StudentSignUpJPanel;
import UserInterface.WorkAreas.StudentRole.StudentWorkAreaJPanel;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.Modifier;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;

/**
 * Integration checks for the final Assignment 3 functionality batch.
 */
public class Assignment3Batch4Test {

    private static int checks;

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");

        Business business = ConfigureABusiness.initialize();
        verifyProfileArchitectureAndRoleRoutes(business);
        verifyAdminProfileIdentityAndNavigation(business);
        verifyMissingAdminInformation(business);
        verifyStudentIntegrationAndNavigation(business);
        verifyRegistrationAndManagementPanels(business);

        System.out.println("Assignment 3 Batch 4: " + checks
                + " automated checks passed.");
    }

    private static void verifyProfileArchitectureAndRoleRoutes(
            Business business) {
        check(Modifier.isAbstract(Profile.class.getModifiers()),
                "Profile should remain abstract");
        check(business.getFacultyDirectory() != null,
                "Business should expose its FacultyDirectory");

        UserAccount admin = business.getUserAccountDirectory()
                .AuthenticateUser("admin", "****");
        UserAccount faculty = business.getUserAccountDirectory()
                .AuthenticateUser("faculty", "faculty123");
        UserAccount student = business.getUserAccountDirectory()
                .AuthenticateUser("adam", "****");

        check(admin != null && admin.getAssociatedPersonProfile()
                instanceof EmployeeProfile,
                "Admin login should return an EmployeeProfile");
        check(faculty != null && faculty.getAssociatedPersonProfile()
                instanceof FacultyProfile,
                "Faculty login should return a FacultyProfile");
        check(student != null && student.getAssociatedPersonProfile()
                instanceof StudentProfile,
                "Student login should return a StudentProfile");

        JPanel cards = new JPanel(new CardLayout());
        AdminRoleWorkAreaJPanel adminArea = new AdminRoleWorkAreaJPanel(
                business, (EmployeeProfile)
                        admin.getAssociatedPersonProfile(), cards);
        FacultyWorkAreaJPanel facultyArea = new FacultyWorkAreaJPanel(
                business, cards);
        StudentWorkAreaJPanel studentArea = new StudentWorkAreaJPanel(
                business, (StudentProfile)
                        student.getAssociatedPersonProfile(), cards);
        check(adminArea != null && facultyArea != null && studentArea != null,
                "all three authenticated roles should have work areas");
        check(allButtonsHaveActions(facultyArea),
                "Faculty buttons should use safe placeholder actions");
        check(allButtonsHaveActions(studentArea),
                "Student buttons should use safe actions or navigation");
        check(allButtonsHaveActions(adminArea),
                "Admin buttons should use actions instead of blank screens");
    }

    private static void verifyAdminProfileIdentityAndNavigation(
            Business business) {
        Person person = business.getPersonDirectory().newPerson(
                "Avery Current Admin", "avery.admin@university.edu",
                "617-555-0444");
        EmployeeProfile profile = business.getEmployeeDirectory()
                .newEmployeeProfile(person, "EMP-444");
        UserAccount account = business.getUserAccountDirectory()
                .newUserAccount(profile, "averyadmin", "adminpass");
        UserAccount login = business.getUserAccountDirectory()
                .AuthenticateUser("averyadmin", "adminpass");
        check(login == account,
                "new Admin credentials should authenticate");

        JPanel cards = new JPanel(new CardLayout());
        AdminRoleWorkAreaJPanel adminArea = new AdminRoleWorkAreaJPanel(
                business, (EmployeeProfile)
                        login.getAssociatedPersonProfile(), cards);
        cards.add("Admin", adminArea);

        JButton myProfile = findButton(adminArea, "My Profile");
        check(myProfile != null, "Admin work area should contain My Profile");
        myProfile.doClick();

        AdminProfileJPanel profilePanel = findComponent(
                cards, AdminProfileJPanel.class);
        check(profilePanel != null && profilePanel.isVisible(),
                "Admin My Profile should open a visible profile panel");
        check(hasLabel(profilePanel, "Avery Current Admin"),
                "Admin My Profile should show the authenticated Admin name");
        check(hasLabel(profilePanel, "EMP-444"),
                "Admin My Profile should show the authenticated employee ID");
        check(hasLabel(profilePanel, "avery.admin@university.edu"),
                "Admin My Profile should show the authenticated Admin email");
        check(hasLabel(profilePanel, "617-555-0444"),
                "Admin My Profile should show the authenticated Admin phone");
        check(!hasLabel(profilePanel, "John Smith"),
                "Admin My Profile should not show a hard-coded seeded Admin");

        JButton back = findButton(profilePanel, "Back");
        check(back != null, "Admin My Profile should contain Back");
        back.doClick();
        check(cards.getComponentCount() == 1 && adminArea.isVisible(),
                "Admin My Profile Back should restore the Admin work area");
    }

    private static void verifyMissingAdminInformation(Business business) {
        Person legacyPerson = business.getPersonDirectory()
                .newPerson("Legacy Admin");
        EmployeeProfile legacyProfile = business.getEmployeeDirectory()
                .newEmployeeProfile(legacyPerson);
        AdminProfileJPanel profilePanel = new AdminProfileJPanel(
                business, legacyProfile, new JPanel(new CardLayout()));
        check(hasLabel(profilePanel, "Legacy Admin"),
                "Admin profile should display an available name");
        check(hasLabel(profilePanel, "Not assigned"),
                "Admin profile should handle a missing employee ID");
        check(countLabels(profilePanel, "Not provided") == 2,
                "Admin profile should handle missing email and phone values");
    }

    private static void verifyStudentIntegrationAndNavigation(
            Business business) {
        Person person = business.getPersonDirectory()
                .newPerson("Integrated Student");
        StudentProfile profile = business.getStudentDirectory()
                .newStudentProfile(person);
        UserAccount account = business.getUserAccountDirectory()
                .newUserAccount(profile, "integratedstudent", "studentpass");
        business.getStudentDirectory().assignNuid(profile, "008880001");
        profile.getPerson().setPersonId("Integrated Student Updated");

        check(business.getUserAccountDirectory().AuthenticateUser(
                "integratedstudent", "studentpass") == account,
                "registered Student should authenticate after profile updates");

        JPanel cards = new JPanel(new CardLayout());
        StudentWorkAreaJPanel studentArea = new StudentWorkAreaJPanel(
                business, profile, cards);
        cards.add("Student", studentArea);
        JButton myProfile = findButton(studentArea, "My Profile");
        check(myProfile != null, "Student work area should contain My Profile");
        myProfile.doClick();

        StudentProfileJPanel profilePanel = findComponent(
                cards, StudentProfileJPanel.class);
        check(profilePanel != null && profilePanel.isVisible(),
                "Student My Profile should open without a blank screen");
        check(hasLabel(profilePanel, "Integrated Student Updated"),
                "Student My Profile should show the updated name");
        check(hasLabel(profilePanel, "008880001"),
                "Student My Profile should show the assigned NUID");

        JButton back = findButton(profilePanel, "Back");
        back.doClick();
        check(findComponent(cards, StudentWorkAreaJPanel.class) != null
                && cards.getComponentCount() == 1,
                "Student My Profile Back should restore the work area");
    }

    private static void verifyRegistrationAndManagementPanels(
            Business business) {
        JPanel cards = new JPanel(new CardLayout());
        StudentSignUpJPanel signUp = new StudentSignUpJPanel(
                business, cards, new Runnable() {
                    @Override
                    public void run() {
                    }
                });
        check(countComponents(signUp, JPasswordField.class) == 2,
                "Student registration password fields should be masked");
        check(countComponents(signUp, JComboBox.class) == 0,
                "public registration should not offer privileged roles");

        Person employeePerson = business.getPersonDirectory().newPerson(
                "Integration Employee", "employee.integration@university.edu",
                "617-555-0555");
        business.getEmployeeDirectory().newEmployeeProfile(
                employeePerson, "EMP-555");
        ManagePersonsJPanel employeeManager = new ManagePersonsJPanel(
                business, cards);
        JTable employeeTable = findComponent(employeeManager, JTable.class);
        check(employeeTable != null && employeeTable.getRowCount()
                == business.getEmployeeDirectory().getEmployeeList().size(),
                "employee management should display registered employees");
        check(tableContains(employeeTable, "EMP-555"),
                "employee management should display the new employee ID");
    }

    private static boolean allButtonsHaveActions(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton
                    && ((JButton) component).getActionListeners().length == 0) {
                return false;
            }
            if (component instanceof Container
                    && !allButtonsHaveActions((Container) component)) {
                return false;
            }
        }
        return true;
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
        for (Component component : container.getComponents()) {
            if (component instanceof JButton
                    && text.equals(((JButton) component).getText())) {
                return (JButton) component;
            }
            if (component instanceof Container) {
                JButton found = findButton((Container) component, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static int countComponents(Container container,
            Class<?> componentType) {
        int count = 0;
        for (Component component : container.getComponents()) {
            if (componentType.isInstance(component)) {
                count++;
            }
            if (component instanceof Container) {
                count += countComponents((Container) component,
                        componentType);
            }
        }
        return count;
    }

    private static int countLabels(Container container, String text) {
        int count = 0;
        for (Component component : container.getComponents()) {
            if (component instanceof JLabel
                    && text.equals(((JLabel) component).getText())) {
                count++;
            }
            if (component instanceof Container) {
                count += countLabels((Container) component, text);
            }
        }
        return count;
    }

    private static boolean hasLabel(Container container, String text) {
        return countLabels(container, text) > 0;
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

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
