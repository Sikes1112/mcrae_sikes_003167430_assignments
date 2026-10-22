package UserInterface.WorkAreas.AdminRole.ManagePersonnelWorkResp;

import Business.Business;
import Business.Profiles.EmployeeProfile;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/**
 * Lists registered employees and opens the employee registration screen.
 */
public class ManagePersonsJPanel extends javax.swing.JPanel {

    private JPanel CardSequencePanel;
    private Business business;

    public ManagePersonsJPanel(Business business, JPanel cardSequencePanel) {
        this.business = business;
        this.CardSequencePanel = cardSequencePanel;
        initComponents();
        improveTableLayout();
        refreshTable();
    }

    private void improveTableLayout() {
        jScrollPane1.setBounds(30, 80, 720, 180);
        RegisterEmployeeButton.setBounds(580, 300, 170, 32);
        EmployeeTable.getColumnModel().getColumn(0).setPreferredWidth(160);
        EmployeeTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        EmployeeTable.getColumnModel().getColumn(2).setPreferredWidth(270);
        EmployeeTable.getColumnModel().getColumn(3).setPreferredWidth(140);
    }

    public final void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) EmployeeTable.getModel();
        model.setRowCount(0);

        for (EmployeeProfile employee
                : business.getEmployeeDirectory().getEmployeeList()) {
            Object[] row = new Object[4];
            row[0] = employee;
            row[1] = employee.getEmployeeId() == null
                    ? "Not assigned" : employee.getEmployeeId();
            row[2] = employee.getPerson().getEmail() == null
                    ? "" : employee.getPerson().getEmail();
            row[3] = employee.getPerson().getPhoneNumber() == null
                    ? "" : employee.getPerson().getPhoneNumber();
            model.addRow(row);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Back = new javax.swing.JButton();
        RegisterEmployeeButton = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        EmployeeTable = new javax.swing.JTable();

        setBackground(new java.awt.Color(0, 153, 153));
        setLayout(null);

        Back.setText("<< Back");
        Back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BackActionPerformed(evt);
            }
        });
        add(Back);
        Back.setBounds(30, 300, 90, 32);

        RegisterEmployeeButton.setText("Register Employee >>");
        RegisterEmployeeButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                RegisterEmployeeButtonActionPerformed(evt);
            }
        });
        add(RegisterEmployeeButton);
        RegisterEmployeeButton.setBounds(420, 300, 170, 32);

        jLabel2.setFont(new java.awt.Font("Arial", 0, 24)); // NOI18N
        jLabel2.setText("Registered Employees");
        add(jLabel2);
        jLabel2.setBounds(30, 20, 550, 29);

        EmployeeTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Name", "Employee ID", "Email", "Phone"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        jScrollPane1.setViewportView(EmployeeTable);

        add(jScrollPane1);
        jScrollPane1.setBounds(30, 80, 560, 180);
    }// </editor-fold>//GEN-END:initComponents

    private void BackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BackActionPerformed
        CardSequencePanel.remove(this);
        ((java.awt.CardLayout) CardSequencePanel.getLayout()).previous(
                CardSequencePanel);
    }//GEN-LAST:event_BackActionPerformed

    private void RegisterEmployeeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_RegisterEmployeeButtonActionPerformed
        AdministerPersonJPanel registrationPanel = new AdministerPersonJPanel(
                business, CardSequencePanel, this);
        CardSequencePanel.add("Register Employee", registrationPanel);
        ((java.awt.CardLayout) CardSequencePanel.getLayout()).next(
                CardSequencePanel);
    }//GEN-LAST:event_RegisterEmployeeButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton Back;
    private javax.swing.JTable EmployeeTable;
    private javax.swing.JButton RegisterEmployeeButton;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
