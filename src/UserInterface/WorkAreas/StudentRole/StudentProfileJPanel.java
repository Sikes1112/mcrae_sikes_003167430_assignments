package UserInterface.WorkAreas.StudentRole;

import Business.Business;
import Business.Profiles.StudentProfile;
import javax.swing.JPanel;

/**
 * Displays the signed-in student's name and NUID.
 */
public class StudentProfileJPanel extends javax.swing.JPanel {

    private Business business;
    private StudentProfile student;
    private JPanel cardSequencePanel;

    public StudentProfileJPanel(Business business, StudentProfile student,
            JPanel cardSequencePanel) {
        this.business = business;
        this.student = student;
        this.cardSequencePanel = cardSequencePanel;
        initComponents();
        nameValueLabel.setText(student.getPerson().getPersonId());
        String nuid = student.getNuid();
        nuidValueLabel.setText(nuid == null || nuid.trim().isEmpty()
                ? "Not assigned" : nuid);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        titleLabel = new javax.swing.JLabel();
        nameLabel = new javax.swing.JLabel();
        nameValueLabel = new javax.swing.JLabel();
        nuidLabel = new javax.swing.JLabel();
        nuidValueLabel = new javax.swing.JLabel();
        backButton = new javax.swing.JButton();

        titleLabel.setFont(new java.awt.Font("Dialog", 1, 24)); // NOI18N
        titleLabel.setText("My Student Profile");
        nameLabel.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        nameLabel.setText("Name:");
        nameValueLabel.setText("Student Name");
        nuidLabel.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        nuidLabel.setText("NUID:");
        nuidValueLabel.setText("Not assigned");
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
                            .addComponent(nuidLabel))
                        .addGap(30, 30, 30)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nameValueLabel)
                            .addComponent(nuidValueLabel)))
                    .addComponent(backButton))
                .addContainerGap(400, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(55, 55, 55)
                .addComponent(titleLabel)
                .addGap(45, 45, 45)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nameLabel)
                    .addComponent(nameValueLabel))
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nuidLabel)
                    .addComponent(nuidValueLabel))
                .addGap(40, 40, 40)
                .addComponent(backButton)
                .addContainerGap(180, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backButtonActionPerformed
        StudentWorkAreaJPanel workArea = new StudentWorkAreaJPanel(
                business, student, cardSequencePanel);
        cardSequencePanel.removeAll();
        cardSequencePanel.add("Student", workArea);
        cardSequencePanel.revalidate();
        cardSequencePanel.repaint();
    }//GEN-LAST:event_backButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton backButton;
    private javax.swing.JLabel nameLabel;
    private javax.swing.JLabel nameValueLabel;
    private javax.swing.JLabel nuidLabel;
    private javax.swing.JLabel nuidValueLabel;
    private javax.swing.JLabel titleLabel;
    // End of variables declaration//GEN-END:variables
}
