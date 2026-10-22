package Business;

import Business.Person.Person;
import Business.Profiles.FacultyProfile;
import Business.Profiles.StudentProfile;
import Business.UserAccounts.UserAccount;
import Business.UserAccounts.UserAccountDirectory;
import UserInterface.WorkAreas.FacultyRole.FacultyWorkAreaJPanel;
import UserInterface.WorkAreas.StudentRole.StudentProfileJPanel;
import UserInterface.WorkAreas.StudentRole.StudentSignUpJPanel;
import UserInterface.WorkAreas.StudentRole.StudentWorkAreaJPanel;
import java.awt.Component;
import java.awt.Container;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

/**
 * Small regression harness for the functional portion delivered in Batch 1.
 */
public class Assignment3Batch1Test {

    private static int checks;

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");

        Business business = ConfigureABusiness.initialize();
        UserAccountDirectory accounts = business.getUserAccountDirectory();

        check(accounts.getUserAccountList().size() == 3,
                "three accounts should be prepopulated");

        UserAccount admin = accounts.AuthenticateUser("admin", "****");
        check(admin != null && "Admin".equals(admin.getRole()),
                "seeded Admin should authenticate");
        check(admin.getLastLoginAt() != null,
                "successful login should be recorded");
        check(accounts.AuthenticateUser("admin", "wrong") == null,
                "bad password should be rejected");

        UserAccount faculty = accounts.AuthenticateUser("faculty", "faculty123");
        check(faculty != null && faculty.getAssociatedPersonProfile()
                instanceof FacultyProfile,
                "seeded Faculty should authenticate");
        check("Faculty".equals(faculty.getRole()),
                "faculty role should be assigned by FacultyProfile");

        UserAccount seededStudent = accounts.AuthenticateUser("adam", "****");
        check(seededStudent != null && "Student".equals(seededStudent.getRole()),
                "seeded Student should authenticate");
        StudentProfile seededProfile = (StudentProfile)
                seededStudent.getAssociatedPersonProfile();
        check("001234567".equals(seededProfile.getNuid()),
                "seeded Student should have an NUID");

        Person person = business.getPersonDirectory().newPerson("New Student");
        StudentProfile newProfile = business.getStudentDirectory()
                .newStudentProfile(person);
        accounts.newUserAccount(newProfile, "newstudent", "welcome1");
        UserAccount newStudent = accounts.AuthenticateUser(
                "newstudent", "welcome1");
        check(newStudent != null && "Student".equals(newStudent.getRole()),
                "newly registered Student should authenticate");
        check(newProfile.getNuid() == null,
                "self-registered Student should await NUID assignment");

        expectInvalidAccount(accounts, newProfile, "NEWSTUDENT", "other");
        expectInvalidAccount(accounts, newProfile, "", "other");
        expectInvalidAccount(accounts, newProfile, "another", "");

        JPanel cards = new JPanel(new java.awt.CardLayout());
        StudentSignUpJPanel signUp = new StudentSignUpJPanel(
                business, cards, new Runnable() {
                    @Override
                    public void run() {
                    }
                });
        check(countComponents(signUp, JPasswordField.class) == 2,
                "registration passwords should be obfuscated");

        StudentProfileJPanel profilePanel = new StudentProfileJPanel(
                business, seededProfile, cards);
        check(hasLabel(profilePanel, "Adam Rollen"),
                "My Profile should display the student name");
        check(hasLabel(profilePanel, "001234567"),
                "My Profile should display the student NUID");

        check(new StudentWorkAreaJPanel(business, newProfile, cards) != null,
                "Student work area should initialize");
        check(new FacultyWorkAreaJPanel(business, cards) != null,
                "Faculty work area should initialize");

        System.out.println("Assignment 3 Batch 1: " + checks
                + " automated checks passed.");
    }

    private static void expectInvalidAccount(UserAccountDirectory accounts,
            StudentProfile profile, String username, String password) {
        boolean rejected = false;
        try {
            accounts.newUserAccount(profile, username, password);
        } catch (IllegalArgumentException exception) {
            rejected = true;
        }
        check(rejected, "invalid account data should be rejected");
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

    private static boolean hasLabel(Container container, String text) {
        for (Component component : container.getComponents()) {
            if (component instanceof JLabel
                    && text.equals(((JLabel) component).getText())) {
                return true;
            }
            if (component instanceof Container
                    && hasLabel((Container) component, text)) {
                return true;
            }
        }
        return false;
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
