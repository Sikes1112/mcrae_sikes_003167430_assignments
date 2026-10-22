package Business;

import Business.Person.Person;
import Business.Profiles.EmployeeProfile;
import Business.Profiles.StudentProfile;
import Business.UserAccounts.UserAccount;
import UserInterface.WorkAreas.AdminRole.ManagePersonnelWorkResp.AdministerPersonJPanel;
import UserInterface.WorkAreas.AdminRole.ManagePersonnelWorkResp.ManagePersonsJPanel;
import UserInterface.WorkAreas.AdminRole.ManageStudentWorkResp.ManageStudentsJPanel;
import UserInterface.WorkAreas.StudentRole.StudentProfileJPanel;
import java.awt.Component;
import java.awt.Container;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Focused regression harness for Assignment 3 Batch 2.
 */
public class Assignment3Batch2Test {

    private static int checks;

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");

        testEmployeeRegistration();
        testStudentManagement();

        System.out.println("Assignment 3 Batch 2: " + checks
                + " automated checks passed.");
    }

    private static void testEmployeeRegistration() {
        Business business = ConfigureABusiness.initialize();
        int originalPeople = business.getPersonDirectory()
                .getPersonList().size();
        int originalEmployees = business.getEmployeeDirectory()
                .getEmployeeList().size();

        Person person = business.getPersonDirectory().newPerson(
                "Maria Lopez", "maria.lopez@university.edu", "617-555-0199");
        EmployeeProfile employee = business.getEmployeeDirectory()
                .newEmployeeProfile(person, "EMP-102");

        check(business.getPersonDirectory().getPersonList().size()
                == originalPeople + 1,
                "employee registration should create a Person");
        check(business.getEmployeeDirectory().getEmployeeList().size()
                == originalEmployees + 1,
                "employee registration should create an EmployeeProfile");
        check(employee.getPerson() == person,
                "employee profile should retain its Person");
        check("EMP-102".equals(employee.getEmployeeId()),
                "employee ID should be stored");
        check("maria.lopez@university.edu".equals(person.getEmail()),
                "employee email should be stored");
        check("617-555-0199".equals(person.getPhoneNumber()),
                "employee phone should be stored");

        expectIllegalArgument(new Runnable() {
            @Override
            public void run() {
                business.getPersonDirectory().newPerson("Duplicate Email",
                        "MARIA.LOPEZ@UNIVERSITY.EDU", "617-555-0101");
            }
        }, "duplicate employee email should be rejected");
        expectIllegalArgument(new Runnable() {
            @Override
            public void run() {
                business.getEmployeeDirectory()
                        .newEmployeeProfile(person, "emp-102");
            }
        }, "duplicate employee ID should be rejected");

        JPanel cards = new JPanel(new java.awt.CardLayout());
        ManagePersonsJPanel listPanel = new ManagePersonsJPanel(business, cards);
        JTable employeeTable = findComponent(listPanel, JTable.class);
        check(employeeTable != null
                && employeeTable.getRowCount() == originalEmployees + 1,
                "employee table should refresh registered records");
        AdministerPersonJPanel registrationPanel =
                new AdministerPersonJPanel(business, cards, listPanel);
        check(countComponents(registrationPanel, JTextField.class) == 4,
                "employee registration should collect four required fields");
    }

    private static void testStudentManagement() {
        Business business = ConfigureABusiness.initialize();
        int originalStudents = business.getStudentDirectory()
                .getStudentList().size();

        Person studentPerson = business.getPersonDirectory()
                .newPerson("Taylor Green");
        StudentProfile student = business.getStudentDirectory()
                .newStudentProfile(studentPerson);
        check(business.getStudentDirectory().getStudentList().size()
                == originalStudents + 1,
                "Admin should be able to add a student profile");
        check(student.getNuid() == null,
                "a new student may begin without an NUID");

        business.getStudentDirectory().assignNuid(student, "009876543");
        check("009876543".equals(student.getNuid()),
                "Admin should be able to assign an NUID");
        expectIllegalArgument(new Runnable() {
            @Override
            public void run() {
                business.getStudentDirectory().assignNuid(
                        student, "001111111");
            }
        }, "an assigned NUID should not be replaced by the assignment action");

        Person secondPerson = business.getPersonDirectory()
                .newPerson("Jordan Blue");
        StudentProfile secondStudent = business.getStudentDirectory()
                .newStudentProfile(secondPerson);
        expectIllegalArgument(new Runnable() {
            @Override
            public void run() {
                business.getStudentDirectory().assignNuid(
                        secondStudent, "009876543");
            }
        }, "duplicate NUID should be rejected");

        student.getPerson().setPersonId("Taylor Green Updated");
        UserAccount account = business.getUserAccountDirectory()
                .newUserAccount(student, "taylorg", "welcome1");
        UserAccount login = business.getUserAccountDirectory()
                .AuthenticateUser("taylorg", "welcome1");
        check(login == account,
                "updated student should still be able to log in");

        JPanel cards = new JPanel(new java.awt.CardLayout());
        StudentProfileJPanel profilePanel = new StudentProfileJPanel(
                business, student, cards);
        check(hasLabel(profilePanel, "Taylor Green Updated"),
                "Student My Profile should show the updated name");
        check(hasLabel(profilePanel, "009876543"),
                "Student My Profile should show the assigned NUID");

        ManageStudentsJPanel managePanel = new ManageStudentsJPanel(
                business, cards);
        JTable studentTable = findComponent(managePanel, JTable.class);
        check(studentTable != null
                && studentTable.getRowCount() == originalStudents + 2,
                "student table should display current student profiles");

        int removedAccounts = business.getUserAccountDirectory()
                .removeUserAccountsForProfile(student);
        business.getStudentDirectory().removeStudentProfile(student);
        business.getPersonDirectory().removePerson(studentPerson);
        check(removedAccounts == 1,
                "student deletion should remove associated accounts");
        check(!account.isActive(),
                "removed student account should be inactive");
        check(business.getUserAccountDirectory()
                .AuthenticateUser("taylorg", "welcome1") == null,
                "deleted student should no longer authenticate");
        check(business.getStudentDirectory()
                .findStudent("Taylor Green Updated") == null,
                "deleted student profile should leave the StudentDirectory");
        check(business.getPersonDirectory()
                .findPerson("Taylor Green Updated") == null,
                "deleted student Person should leave the PersonDirectory");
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
