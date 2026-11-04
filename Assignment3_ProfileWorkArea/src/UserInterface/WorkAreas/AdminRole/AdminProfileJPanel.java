package UserInterface.WorkAreas.AdminRole;

import Business.Business;
import Business.Person.Person;
import Business.Profiles.EmployeeProfile;
import javax.swing.JPanel;

/**
 * Displays information for the currently authenticated administrator.
 */
public class AdminProfileJPanel extends javax.swing.JPanel {

    private Business business;
    private EmployeeProfile employeeProfile;
    private JPanel cardSequencePanel;

    public AdminProfileJPanel(Business business,
            EmployeeProfile employeeProfile, JPanel cardSequencePanel) {
        this.business = business;
        this.employeeProfile = employeeProfile;
        this.cardSequencePanel = cardSequencePanel;
        initComponents();
        displayProfile();
    }

    private void displayProfile() {
        if (employeeProfile == null || employeeProfile.getPerson() == null) {
            nameValueLabel.setText("Not available");
            employeeIdValueLabel.setText("Not assigned");
            emailValueLabel.setText("Not provided");
            phoneValueLabel.setText("Not provided");
            return;
        }

        Person person = employeeProfile.getPerson();
        nameValueLabel.setText(displayValue(
                person.getPersonId(), "Not available"));
        employeeIdValueLabel.setText(displayValue(
                employeeProfile.getEmployeeId(), "Not assigned"));
        emailValueLabel.setText(displayValue(
                person.getEmail(), "Not provided"));
        phoneValueLabel.setText(displayValue(
                person.getPhoneNumber(), "Not provided"));
    }

    private String displayValue(String value, String emptyValue) {
        return value == null || value.trim().isEmpty()
                ? emptyValue : value;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        titleLabel = new javax.swing.JLabel();
        nameLabel = new javax.swing.JLabel();
        nameValueLabel = new javax.swing.JLabel();
        employeeIdLabel = new javax.swing.JLabel();
        employeeIdValueLabel = new javax.swing.JLabel();
        emailLabel = new javax.swing.JLabel();
        emailValueLabel = new javax.swing.JLabel();
        phoneLabel = new javax.swing.JLabel();
        phoneValueLabel = new javax.swing.JLabel();
        backButton = new javax.swing.JButton();

        titleLabel.setFont(new java.awt.Font("Dialog", 1, 24)); // NOI18N
        titleLabel.setText("My Admin Profile");

        nameLabel.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        nameLabel.setText("Name:");

        nameValueLabel.setText("Not available");

        employeeIdLabel.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        employeeIdLabel.setText("Employee ID:");

        employeeIdValueLabel.setText("Not assigned");

        emailLabel.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        emailLabel.setText("Email:");

        emailValueLabel.setText("Not provided");

        phoneLabel.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        phoneLabel.setText("Phone:");

        phoneValueLabel.setText("Not provided");

        backButton.setText("Back");
        backButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(90, 90, 90)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(titleLabel)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nameLabel)
                            .addComponent(employeeIdLabel)
                            .addComponent(emailLabel)
                            .addComponent(phoneLabel))
                        .addGap(30, 30, 30)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nameValueLabel)
                            .addComponent(employeeIdValueLabel)
                            .addComponent(emailValueLabel)
                            .addComponent(phoneValueLabel)))
                    .addComponent(backButton))
                .addContainerGap(400, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(55, 55, 55)
                .addComponent(titleLabel)
                .addGap(40, 40, 40)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nameLabel)
                    .addComponent(nameValueLabel))
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(employeeIdLabel)
                    .addComponent(employeeIdValueLabel))
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(emailLabel)
                    .addComponent(emailValueLabel))
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(phoneLabel)
                    .addComponent(phoneValueLabel))
                .addGap(40, 40, 40)
                .addComponent(backButton)
                .addContainerGap(120, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        cardSequencePanel.remove(this);
        ((java.awt.CardLayout) cardSequencePanel.getLayout()).previous(
                cardSequencePanel);
    }//GEN-LAST:event_backButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton backButton;
    private javax.swing.JLabel emailLabel;
    private javax.swing.JLabel emailValueLabel;
    private javax.swing.JLabel employeeIdLabel;
    private javax.swing.JLabel employeeIdValueLabel;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JLabel nameValueLabel;
    private javax.swing.JLabel phoneLabel;
    private javax.swing.JLabel phoneValueLabel;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
