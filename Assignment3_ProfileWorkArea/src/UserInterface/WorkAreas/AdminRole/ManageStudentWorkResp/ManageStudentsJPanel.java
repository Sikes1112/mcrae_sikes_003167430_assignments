package UserInterface.WorkAreas.AdminRole.ManageStudentWorkResp;

import Business.Business;
import Business.Person.Person;
import Business.Profiles.StudentProfile;
import Business.UserAccounts.UserAccount;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Admin work area for adding, updating, deleting, and assigning NUIDs to
 * student profiles.
 */
public class ManageStudentsJPanel extends javax.swing.JPanel {

    private JPanel CardSequencePanel;
    private Business business;
    private StudentProfile selectedStudent;

    public ManageStudentsJPanel(Business business, JPanel cardSequencePanel) {
        this.business = business;
        this.CardSequencePanel = cardSequencePanel;
        initComponents();
        refreshTable();
    }

    public final void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) StudentTable.getModel();
        model.setRowCount(0);

        for (StudentProfile student
                : business.getStudentDirectory().getStudentList()) {
            UserAccount account = business.getUserAccountDirectory()
                    .findUserAccountForProfile(student);
            Object[] row = new Object[3];
            row[0] = student;
            row[1] = student.getNuid() == null
                    ? "Not assigned" : student.getNuid();
            row[2] = account == null
                    ? "No account" : account.getUserLoginName();
            model.addRow(row);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        BackButton = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        StudentTable = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        NameTextField = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        NuidTextField = new javax.swing.JTextField();
        AddButton = new javax.swing.JButton();
        UpdateButton = new javax.swing.JButton();
        AssignNuidButton = new javax.swing.JButton();
        DeleteButton = new javax.swing.JButton();

        setBackground(new java.awt.Color(0, 153, 153));
        setLayout(null);

        BackButton.setText("<< Back");
        BackButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BackButtonActionPerformed(evt);
            }
        });
        add(BackButton);
        BackButton.setBounds(30, 400, 90, 32);

        jLabel1.setFont(new java.awt.Font("Arial", 0, 24)); // NOI18N
        jLabel1.setText("Manage Students");
        add(jLabel1);
        jLabel1.setBounds(30, 20, 550, 29);

        StudentTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Student Name", "NUID", "User Account"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        StudentTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                StudentTableMousePressed(evt);
            }
        });
        jScrollPane1.setViewportView(StudentTable);
        add(jScrollPane1);
        jScrollPane1.setBounds(30, 70, 560, 150);

        jLabel2.setText("Student Name *");
        add(jLabel2);
        jLabel2.setBounds(50, 255, 110, 16);
        add(NameTextField);
        NameTextField.setBounds(170, 250, 220, 26);

        jLabel3.setText("NUID");
        add(jLabel3);
        jLabel3.setBounds(50, 300, 110, 16);
        add(NuidTextField);
        NuidTextField.setBounds(170, 295, 220, 26);

        AddButton.setText("Add Student");
        AddButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AddButtonActionPerformed(evt);
            }
        });
        add(AddButton);
        AddButton.setBounds(420, 245, 150, 32);

        UpdateButton.setText("Update Name");
        UpdateButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UpdateButtonActionPerformed(evt);
            }
        });
        add(UpdateButton);
        UpdateButton.setBounds(420, 285, 150, 32);

        AssignNuidButton.setText("Assign NUID");
        AssignNuidButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                AssignNuidButtonActionPerformed(evt);
            }
        });
        add(AssignNuidButton);
        AssignNuidButton.setBounds(420, 325, 150, 32);

        DeleteButton.setText("Delete Student");
        DeleteButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                DeleteButtonActionPerformed(evt);
            }
        });
        add(DeleteButton);
        DeleteButton.setBounds(420, 365, 150, 32);
    }// </editor-fold>//GEN-END:initComponents

    private void BackButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BackButtonActionPerformed
        CardSequencePanel.remove(this);
        ((java.awt.CardLayout) CardSequencePanel.getLayout()).previous(
                CardSequencePanel);
    }//GEN-LAST:event_BackButtonActionPerformed

    private void StudentTableMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_StudentTableMousePressed
        int selectedRow = StudentTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        selectedStudent = (StudentProfile) StudentTable.getValueAt(
                selectedRow, 0);
        NameTextField.setText(selectedStudent.getPerson().getPersonId());
        NuidTextField.setText(selectedStudent.getNuid() == null
                ? "" : selectedStudent.getNuid());
    }//GEN-LAST:event_StudentTableMousePressed

    private void AddButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AddButtonActionPerformed
        String name = NameTextField.getText().trim();
        String nuid = NuidTextField.getText().trim();
        if (name.isEmpty()) {
            showWarning("Student name is required.");
            return;
        }
        if (!nuid.isEmpty()
                && business.getStudentDirectory().findStudentByNuid(nuid)
                        != null) {
            showError("That NUID is already assigned.");
            return;
        }

        Person person = null;
        StudentProfile student = null;
        try {
            person = business.getPersonDirectory().newPerson(name);
            student = business.getStudentDirectory().newStudentProfile(person);
            if (!nuid.isEmpty()) {
                business.getStudentDirectory().assignNuid(student, nuid);
            }
            refreshAndClear();
            JOptionPane.showMessageDialog(this,
                    "Student profile added successfully.",
                    "Student Added", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException exception) {
            if (student != null) {
                business.getStudentDirectory().removeStudentProfile(student);
            }
            if (person != null) {
                business.getPersonDirectory().removePerson(person);
            }
            showError(exception.getMessage());
        }
    }//GEN-LAST:event_AddButtonActionPerformed

    private void UpdateButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UpdateButtonActionPerformed
        if (!hasSelectedStudent()) {
            return;
        }
        String name = NameTextField.getText().trim();
        if (name.isEmpty()) {
            showWarning("Student name is required.");
            return;
        }
        selectedStudent.getPerson().setPersonId(name);
        refreshAndClear();
        JOptionPane.showMessageDialog(this,
                "Student information updated successfully.",
                "Student Updated", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_UpdateButtonActionPerformed

    private void AssignNuidButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_AssignNuidButtonActionPerformed
        if (!hasSelectedStudent()) {
            return;
        }
        String nuid = NuidTextField.getText().trim();
        if (nuid.isEmpty()) {
            showWarning("Enter an NUID to assign.");
            return;
        }
        try {
            business.getStudentDirectory().assignNuid(selectedStudent, nuid);
            refreshAndClear();
            JOptionPane.showMessageDialog(this,
                    "NUID assigned successfully.",
                    "NUID Assigned", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }//GEN-LAST:event_AssignNuidButtonActionPerformed

    private void DeleteButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_DeleteButtonActionPerformed
        if (!hasSelectedStudent()) {
            return;
        }
        int response = JOptionPane.showConfirmDialog(this,
                "Delete " + selectedStudent.getPerson().getPersonId()
                + " and any associated user account?",
                "Confirm Student Deletion", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (response != JOptionPane.YES_OPTION) {
            return;
        }

        business.getUserAccountDirectory()
                .removeUserAccountsForProfile(selectedStudent);
        Person person = selectedStudent.getPerson();
        business.getStudentDirectory().removeStudentProfile(selectedStudent);
        business.getPersonDirectory().removePerson(person);
        refreshAndClear();
        JOptionPane.showMessageDialog(this,
                "Student profile deleted successfully.",
                "Student Deleted", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_DeleteButtonActionPerformed

    private boolean hasSelectedStudent() {
        if (selectedStudent == null) {
            showWarning("Select a student first.");
            return false;
        }
        return true;
    }

    private void refreshAndClear() {
        selectedStudent = null;
        NameTextField.setText("");
        NuidTextField.setText("");
        refreshTable();
        StudentTable.clearSelection();
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Student Information", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Unable to Manage Student", JOptionPane.ERROR_MESSAGE);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton AddButton;
    private javax.swing.JButton AssignNuidButton;
    private javax.swing.JButton BackButton;
    private javax.swing.JButton DeleteButton;
    private javax.swing.JTextField NameTextField;
    private javax.swing.JTextField NuidTextField;
    private javax.swing.JTable StudentTable;
    private javax.swing.JButton UpdateButton;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
