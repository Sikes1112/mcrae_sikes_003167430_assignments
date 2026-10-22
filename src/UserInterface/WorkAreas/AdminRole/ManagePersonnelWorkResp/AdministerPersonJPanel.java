package UserInterface.WorkAreas.AdminRole.ManagePersonnelWorkResp;

import Business.Business;
import Business.Person.Person;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Collects the minimum person and employee information required to register an
 * employee.
 */
public class AdministerPersonJPanel extends javax.swing.JPanel {

    private JPanel CardSequencePanel;
    private Business business;
    private ManagePersonsJPanel managePersonsPanel;

    public AdministerPersonJPanel(Business business, JPanel cardSequencePanel) {
        this(business, cardSequencePanel, null);
    }

    public AdministerPersonJPanel(Business business, JPanel cardSequencePanel,
            ManagePersonsJPanel managePersonsPanel) {
        this.business = business;
        this.CardSequencePanel = cardSequencePanel;
        this.managePersonsPanel = managePersonsPanel;
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Back = new javax.swing.JButton();
        SaveButton = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        NameTextField = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        EmployeeIdTextField = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        EmailTextField = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        PhoneTextField = new javax.swing.JTextField();

        setBackground(new java.awt.Color(0, 153, 153));
        setLayout(null);

        Back.setText("<< Back");
        Back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BackActionPerformed(evt);
            }
        });
        add(Back);
        Back.setBounds(30, 330, 90, 32);

        SaveButton.setText("Register Employee");
        SaveButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SaveButtonActionPerformed(evt);
            }
        });
        add(SaveButton);
        SaveButton.setBounds(420, 330, 170, 32);

        jLabel2.setFont(new java.awt.Font("Arial", 0, 24)); // NOI18N
        jLabel2.setText("Register Employee");
        add(jLabel2);
        jLabel2.setBounds(30, 20, 550, 29);

        jLabel3.setText("Name *");
        add(jLabel3);
        jLabel3.setBounds(80, 90, 100, 16);
        add(NameTextField);
        NameTextField.setBounds(210, 85, 280, 26);

        jLabel4.setText("Employee ID *");
        add(jLabel4);
        jLabel4.setBounds(80, 140, 110, 16);
        add(EmployeeIdTextField);
        EmployeeIdTextField.setBounds(210, 135, 280, 26);

        jLabel5.setText("Email *");
        add(jLabel5);
        jLabel5.setBounds(80, 190, 100, 16);
        add(EmailTextField);
        EmailTextField.setBounds(210, 185, 280, 26);

        jLabel6.setText("Phone *");
        add(jLabel6);
        jLabel6.setBounds(80, 240, 100, 16);
        add(PhoneTextField);
        PhoneTextField.setBounds(210, 235, 280, 26);
    }// </editor-fold>//GEN-END:initComponents

    private void BackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BackActionPerformed
        if (managePersonsPanel != null) {
            managePersonsPanel.refreshTable();
        }
        CardSequencePanel.remove(this);
        ((java.awt.CardLayout) CardSequencePanel.getLayout()).previous(
                CardSequencePanel);
    }//GEN-LAST:event_BackActionPerformed

    private void SaveButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_SaveButtonActionPerformed
        String name = NameTextField.getText().trim();
        String employeeId = EmployeeIdTextField.getText().trim();
        String email = EmailTextField.getText().trim();
        String phone = PhoneTextField.getText().trim();

        if (name.isEmpty() || employeeId.isEmpty()
                || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Name, employee ID, email, and phone are required.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (business.getEmployeeDirectory()
                .findEmployeeByEmployeeId(employeeId) != null) {
            JOptionPane.showMessageDialog(this,
                    "That employee ID is already registered.",
                    "Duplicate Employee", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (business.getPersonDirectory().findPersonByEmail(email) != null) {
            JOptionPane.showMessageDialog(this,
                    "That email address is already registered.",
                    "Duplicate Employee", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Person person = null;
        try {
            person = business.getPersonDirectory()
                    .newPerson(name, email, phone);
            business.getEmployeeDirectory()
                    .newEmployeeProfile(person, employeeId);
            if (managePersonsPanel != null) {
                managePersonsPanel.refreshTable();
            }
            clearFields();
            JOptionPane.showMessageDialog(this,
                    "Employee registered successfully.",
                    "Employee Registered", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException exception) {
            if (person != null) {
                business.getPersonDirectory().removePerson(person);
            }
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "Unable to Register Employee", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_SaveButtonActionPerformed

    private void clearFields() {
        NameTextField.setText("");
        EmployeeIdTextField.setText("");
        EmailTextField.setText("");
        PhoneTextField.setText("");
        NameTextField.requestFocusInWindow();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Back;
    private javax.swing.JTextField EmailTextField;
    private javax.swing.JTextField EmployeeIdTextField;
    private javax.swing.JTextField NameTextField;
    private javax.swing.JTextField PhoneTextField;
    private javax.swing.JButton SaveButton;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    // End of variables declaration//GEN-END:variables
}
