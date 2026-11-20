package Business;

import Business.Person.Person;
import Business.Profiles.EmployeeProfile;
import Business.Profiles.StudentProfile;
import Business.UserAccounts.UserAccount;
import UserInterface.WorkAreas.AdminRole.AdministerUserAccountsWorkResp.AdminUserAccount;
import UserInterface.WorkAreas.AdminRole.ManagePersonnelWorkResp.AdministerPersonJPanel;
import UserInterface.WorkAreas.AdminRole.ManagePersonnelWorkResp.ManagePersonsJPanel;
import UserInterface.WorkAreas.StudentRole.StudentProfileJPanel;
import UserInterface.WorkAreas.StudentRole.StudentWorkAreaJPanel;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Regression checks for the final UI navigation corrections.
 */
public class Assignment3FinalUiNavigationTest {

    private static int checks;

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");

        verifyStudentProfilePreservesParentCard();
        verifyEmployeeCancelDoesNotSave();
        verifyAccountCancelDoesNotSave();

        System.out.println("Assignment 3 final UI navigation: " + checks
                + " automated checks passed.");
    }

    private static void verifyStudentProfilePreservesParentCard() {
        Business business = ConfigureABusiness.initialize();
        StudentProfile student = business.getStudentDirectory()
                .getStudentList().get(0);
        JPanel cards = new JPanel(new CardLayout());
        StudentWorkAreaJPanel studentArea = new StudentWorkAreaJPanel(
                business, student, cards);
        studentArea.putClientProperty("navigation-state", "preserved");
        cards.add("Student", studentArea);

        findButton(studentArea, "My Profile").doClick();
        StudentProfileJPanel profilePanel = findComponent(
                cards, StudentProfileJPanel.class);
        check(profilePanel != null && profilePanel.isVisible(),
                "Student My Profile should open as a visible child card");
        check(cards.getComponentCount() == 2,
                "Student My Profile should preserve its parent card");

        findButton(profilePanel, "Back").doClick();
        check(cards.getComponentCount() == 1 && studentArea.isVisible(),
                "Student profile Back should restore the existing parent");
        check("preserved".equals(
                studentArea.getClientProperty("navigation-state")),
                "Student profile Back should not reconstruct the parent");
    }

    private static void verifyEmployeeCancelDoesNotSave()
            throws Exception {
        Business business = ConfigureABusiness.initialize();
        JPanel cards = new JPanel(new CardLayout());
        ManagePersonsJPanel manager = new ManagePersonsJPanel(
                business, cards);
        cards.add("Employees", manager);
        int employeeCount = business.getEmployeeDirectory()
                .getEmployeeList().size();

        findButton(manager, "Register Employee >>").doClick();
        AdministerPersonJPanel form = findComponent(
                cards, AdministerPersonJPanel.class);
        setText(form, "NameTextField", "Unsaved Employee");
        setText(form, "EmployeeIdTextField", "EMP-UNSAVED");
        setText(form, "EmailTextField", "unsaved@university.edu");
        setText(form, "PhoneTextField", "617-555-0999");
        findButton(form, "Cancel").doClick();

        check(cards.getComponentCount() == 1 && manager.isVisible(),
                "Employee Cancel should return to the employee list");
        check(business.getEmployeeDirectory().getEmployeeList().size()
                == employeeCount,
                "Employee Cancel should not save entered data");
    }

    private static void verifyAccountCancelDoesNotSave()
            throws Exception {
        Business business = ConfigureABusiness.initialize();
        JPanel cards = new JPanel(new CardLayout());
        JPanel parent = new JPanel();
        cards.add("Accounts", parent);
        int accountCount = business.getUserAccountDirectory()
                .getUserAccountList().size();

        AdminUserAccount form = new AdminUserAccount(
                business, null, cards, null);
        cards.add("Create Account", form);
        ((CardLayout) cards.getLayout()).next(cards);
        getField(form, "UserNameTextField", JTextField.class)
                .setText("unsaved-account");
        getField(form, "PasswordField", JPasswordField.class)
                .setText("unsaved-password");
        findButton(form, "Cancel").doClick();

        check(cards.getComponentCount() == 1 && parent.isVisible(),
                "Account Cancel should return to the account list");
        check(business.getUserAccountDirectory().getUserAccountList().size()
                == accountCount,
                "Account Cancel should not save entered data");
        UserAccount account = business.getUserAccountDirectory()
                .findUserAccountByUsername("unsaved-account");
        check(account == null,
                "Account Cancel should leave no account behind");
    }

    private static void setText(Object target, String fieldName,
            String value) throws Exception {
        getField(target, fieldName, JTextField.class).setText(value);
    }

    private static <T> T getField(Object target, String fieldName,
            Class<T> fieldType) throws Exception {
        java.lang.reflect.Field field = target.getClass()
                .getDeclaredField(fieldName);
        field.setAccessible(true);
        return fieldType.cast(field.get(target));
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

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
