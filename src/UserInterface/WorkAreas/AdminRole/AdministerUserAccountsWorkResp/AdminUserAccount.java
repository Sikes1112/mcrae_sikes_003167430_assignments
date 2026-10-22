/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package UserInterface.WorkAreas.AdminRole.AdministerUserAccountsWorkResp;

import Business.Business;
import Business.Profiles.EmployeeProfile;
import Business.Profiles.FacultyProfile;
import Business.Profiles.Profile;
import Business.Profiles.StudentProfile;
import Business.UserAccounts.UserAccount;
import java.awt.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 *h
 * @author kal bugrara
 */

public class AdminUserAccount extends javax.swing.JPanel {

    /**
     * Creates new form ManageSuppliersJPanel
     */
    JPanel CardSequencePanel;
    Business business;
    UserAccount selecteduseraccount;
    ManageUserAccountsJPanel manageAccountsPanel;
    private JTextField UserNameTextField;
    private JPasswordField PasswordField;
    private JComboBox<Profile> ProfileComboBox;
    private JLabel RoleValueLabel;
    private JLabel LastActivityValueLabel;
    private JLabel LastUpdatedValueLabel;
    private final DateTimeFormatter timestampFormat =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AdminUserAccount(UserAccount sua, JPanel jp) {
        this(null, sua, jp, null);
    }

    public AdminUserAccount(Business business, UserAccount account,
            JPanel cardSequencePanel,
            ManageUserAccountsJPanel manageAccountsPanel) {
        this.business = business;
        this.CardSequencePanel = cardSequencePanel;
        this.selecteduseraccount = account;
        this.manageAccountsPanel = manageAccountsPanel;
        initComponents();
        configureAccountEditor();
    }

    private void configureAccountEditor() {
        jLabel2.setText(selecteduseraccount == null
                ? "Create User Account" : "Update User Account");

        addLabel("Username *", 70);
        UserNameTextField = new JTextField();
        UserNameTextField.setBounds(220, 65, 300, 26);
        add(UserNameTextField);

        addLabel("Password *", 115);
        PasswordField = new JPasswordField();
        PasswordField.setBounds(220, 110, 300, 26);
        add(PasswordField);

        addLabel("Associated Profile *", 160);
        ProfileComboBox = new JComboBox<Profile>();
        ProfileComboBox.setBounds(220, 155, 300, 26);
        ProfileComboBox.setRenderer(new ProfileListCellRenderer());
        ProfileComboBox.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateRoleLabel();
            }
        });
        add(ProfileComboBox);

        addLabel("Role", 205);
        RoleValueLabel = new JLabel("Not selected");
        RoleValueLabel.setBounds(220, 200, 300, 26);
        add(RoleValueLabel);

        addLabel("Last Activity", 250);
        LastActivityValueLabel = new JLabel("Never");
        LastActivityValueLabel.setBounds(220, 245, 300, 26);
        add(LastActivityValueLabel);

        addLabel("Last Updated", 285);
        LastUpdatedValueLabel = new JLabel("Not created");
        LastUpdatedValueLabel.setBounds(220, 280, 300, 26);
        add(LastUpdatedValueLabel);

        Back.setText(selecteduseraccount == null
                ? "Create Account" : "Update Account");
        Back.setBounds(420, 335, 160, 32);
        Back1.setBounds(40, 335, 100, 32);

        populateProfiles();
        displayAccountDetails();
    }

    private void addLabel(String text, int yPosition) {
        JLabel label = new JLabel(text);
        label.setBounds(70, yPosition, 140, 26);
        add(label);
    }

    private void populateProfiles() {
        if (business == null) {
            return;
        }
        for (EmployeeProfile employee
                : business.getEmployeeDirectory().getEmployeeList()) {
            ProfileComboBox.addItem(employee);
        }
        for (FacultyProfile faculty
                : business.getFacultyDirectory().getFacultyList()) {
            ProfileComboBox.addItem(faculty);
        }
        for (StudentProfile student
                : business.getStudentDirectory().getStudentList()) {
            ProfileComboBox.addItem(student);
        }
    }

    private void displayAccountDetails() {
        if (selecteduseraccount == null) {
            updateRoleLabel();
            return;
        }
        UserNameTextField.setText(selecteduseraccount.getUserLoginName());
        ProfileComboBox.setSelectedItem(
                selecteduseraccount.getAssociatedPersonProfile());
        LastActivityValueLabel.setText(formatTimestamp(
                selecteduseraccount.getLastLoginAt(), "Never"));
        LastUpdatedValueLabel.setText(formatTimestamp(
                selecteduseraccount.getLastUpdatedAt(), "Never"));
        updateRoleLabel();
    }

    private void updateRoleLabel() {
        Profile profile = (Profile) ProfileComboBox.getSelectedItem();
        RoleValueLabel.setText(profile == null
                ? "Not selected" : profile.getRole());
    }

    private String formatTimestamp(LocalDateTime timestamp,
            String emptyValue) {
        return timestamp == null ? emptyValue : timestamp.format(timestampFormat);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Back = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        Back1 = new javax.swing.JButton();

        setBackground(new java.awt.Color(0, 153, 153));
        setLayout(null);

        Back.setText("Update>>");
        Back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BackActionPerformed(evt);
            }
        });
        add(Back);
        Back.setBounds(480, 290, 100, 32);

        jLabel2.setFont(new java.awt.Font("Arial", 0, 24)); // NOI18N
        jLabel2.setText("Administer User Account");
        add(jLabel2);
        jLabel2.setBounds(21, 20, 550, 29);

        Back1.setText("<< Back");
        Back1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                Back1ActionPerformed(evt);
            }
        });
        add(Back1);
        Back1.setBounds(40, 290, 100, 32);
    }// </editor-fold>//GEN-END:initComponents

    private void BackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BackActionPerformed
        if (business == null) {
            JOptionPane.showMessageDialog(this,
                    "Business data is unavailable.",
                    "Unable to Save Account", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String username = UserNameTextField.getText().trim();
        String password = new String(PasswordField.getPassword());
        Profile profile = (Profile) ProfileComboBox.getSelectedItem();

        if (username.isEmpty() || password.trim().isEmpty()
                || profile == null) {
            JOptionPane.showMessageDialog(this,
                    "Username, password, and profile are required.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (selecteduseraccount == null) {
                business.getUserAccountDirectory().newUserAccount(
                        profile, username, password);
                JOptionPane.showMessageDialog(this,
                        "User account created successfully.",
                        "Account Created", JOptionPane.INFORMATION_MESSAGE);
            } else {
                business.getUserAccountDirectory().updateUserAccount(
                        selecteduseraccount, profile, username, password);
                JOptionPane.showMessageDialog(this,
                        "User account updated successfully.",
                        "Account Updated", JOptionPane.INFORMATION_MESSAGE);
            }
            if (manageAccountsPanel != null) {
                manageAccountsPanel.refreshTable();
            }
            returnToAccountList();
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "Unable to Save Account", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_BackActionPerformed

    private void Back1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Back1ActionPerformed
        returnToAccountList();

    }//GEN-LAST:event_Back1ActionPerformed

    private void returnToAccountList() {
        CardSequencePanel.remove(this);
        ((java.awt.CardLayout) CardSequencePanel.getLayout()).previous(
                CardSequencePanel);
    }

    private static class ProfileListCellRenderer
            extends DefaultListCellRenderer {

        @Override
        public Component getListCellRendererComponent(JList<?> list,
                Object value, int index, boolean isSelected,
                boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index,
                    isSelected, cellHasFocus);
            if (value instanceof Profile) {
                Profile profile = (Profile) value;
                setText(profile.getPerson().getPersonId()
                        + " (" + profile.getRole() + ")");
            }
            return this;
        }
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Back;
    private javax.swing.JButton Back1;
    private javax.swing.JLabel jLabel2;
    // End of variables declaration//GEN-END:variables

}
