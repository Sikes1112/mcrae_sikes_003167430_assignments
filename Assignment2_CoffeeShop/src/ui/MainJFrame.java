/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ui;

import java.awt.CardLayout;
import model.Business;
import model.Customer;
import model.Order;
import model.Product;

/**
 *
 * @author sikesmcrae
 */
public class MainJFrame extends javax.swing.JFrame {

    private Business business;

    /**
     * Creates new form MainJFrame
     */
    public MainJFrame() {
        initComponents();
        business = new Business();
        initializeData();
    }

    private void initializeData() {
        Product latte = business.getProductCatalog().addProduct();
        latte.setProductId(101);
        latte.setProductName("Latte");
        latte.setCategory("Coffee");
        latte.setPrice(4.75);
        latte.setNumber(25);
        latte.setPreparationTime(5.0f);

        Product cappuccino = business.getProductCatalog().addProduct();
        cappuccino.setProductId(102);
        cappuccino.setProductName("Cappuccino");
        cappuccino.setCategory("Coffee");
        cappuccino.setPrice(4.50);
        cappuccino.setNumber(20);
        cappuccino.setPreparationTime(6.0f);

        Product greenTea = business.getProductCatalog().addProduct();
        greenTea.setProductId(103);
        greenTea.setProductName("Green Tea");
        greenTea.setCategory("Tea");
        greenTea.setPrice(3.25);
        greenTea.setNumber(30);
        greenTea.setPreparationTime(4.0f);

        Product blueberryMuffin = business.getProductCatalog().addProduct();
        blueberryMuffin.setProductId(104);
        blueberryMuffin.setProductName("Blueberry Muffin");
        blueberryMuffin.setCategory("Bakery");
        blueberryMuffin.setPrice(3.95);
        blueberryMuffin.setNumber(15);
        blueberryMuffin.setPreparationTime(2.0f);

        Product turkeySandwich = business.getProductCatalog().addProduct();
        turkeySandwich.setProductId(105);
        turkeySandwich.setProductName("Turkey Sandwich");
        turkeySandwich.setCategory("Food");
        turkeySandwich.setPrice(8.50);
        turkeySandwich.setNumber(12);
        turkeySandwich.setPreparationTime(10.0f);

        Customer alexOne = business.getCustomerDirectory().addCustomer();
        alexOne.setCustomerId(201);
        alexOne.setFirstName("Alex");
        alexOne.setLastName("Lee");
        alexOne.setContact("617-555-0101");

        Customer alexTwo = business.getCustomerDirectory().addCustomer();
        alexTwo.setCustomerId(202);
        alexTwo.setFirstName("Alex");
        alexTwo.setLastName("Lee");
        alexTwo.setContact("617-555-0102");

        Customer alexThree = business.getCustomerDirectory().addCustomer();
        alexThree.setCustomerId(203);
        alexThree.setFirstName("Alex");
        alexThree.setLastName("Lee");
        alexThree.setContact("617-555-0103");

        Customer jamieBrown = business.getCustomerDirectory().addCustomer();
        jamieBrown.setCustomerId(204);
        jamieBrown.setFirstName("Jamie");
        jamieBrown.setLastName("Brown");
        jamieBrown.setContact("617-555-0104");

        Customer morganDavis = business.getCustomerDirectory().addCustomer();
        morganDavis.setCustomerId(205);
        morganDavis.setFirstName("Morgan");
        morganDavis.setLastName("Davis");
        morganDavis.setContact("617-555-0105");

        Order firstOrder = business.getOrderDirectory().addOrder();
        firstOrder.setOrderId(301);
        firstOrder.setOrderDateTime("2026-10-05 08:30 AM");
        firstOrder.setOrderType("Dine-in");
        firstOrder.setPaymentMethod("Card");
        firstOrder.setOrderStatus("Completed");
        firstOrder.setCustomer(alexOne);
        firstOrder.setProduct(latte);

        Order secondOrder = business.getOrderDirectory().addOrder();
        secondOrder.setOrderId(302);
        secondOrder.setOrderDateTime("2026-10-05 09:15 AM");
        secondOrder.setOrderType("Takeout");
        secondOrder.setPaymentMethod("Cash");
        secondOrder.setOrderStatus("Ready");
        secondOrder.setCustomer(alexOne);
        secondOrder.setProduct(blueberryMuffin);

        Order thirdOrder = business.getOrderDirectory().addOrder();
        thirdOrder.setOrderId(303);
        thirdOrder.setOrderDateTime("2026-10-05 10:00 AM");
        thirdOrder.setOrderType("Pickup");
        thirdOrder.setPaymentMethod("Mobile");
        thirdOrder.setOrderStatus("Preparing");
        thirdOrder.setCustomer(alexTwo);
        thirdOrder.setProduct(cappuccino);

        Order fourthOrder = business.getOrderDirectory().addOrder();
        fourthOrder.setOrderId(304);
        fourthOrder.setOrderDateTime("2026-10-05 11:20 AM");
        fourthOrder.setOrderType("Dine-in");
        fourthOrder.setPaymentMethod("Card");
        fourthOrder.setOrderStatus("Pending");
        fourthOrder.setCustomer(jamieBrown);
        fourthOrder.setProduct(turkeySandwich);

        Order fifthOrder = business.getOrderDirectory().addOrder();
        fifthOrder.setOrderId(305);
        fifthOrder.setOrderDateTime("2026-10-05 12:05 PM");
        fifthOrder.setOrderType("Takeout");
        fifthOrder.setPaymentMethod("Mobile");
        fifthOrder.setOrderStatus("Ready");
        fifthOrder.setCustomer(morganDavis);
        fifthOrder.setProduct(greenTea);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        java.awt.GridBagConstraints gridBagConstraints;

        navigationPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        btnAddCustomerOrder = new javax.swing.JButton();
        btnManageProducts = new javax.swing.JButton();
        btnSearchCustomers = new javax.swing.JButton();
        btnListOrders = new javax.swing.JButton();
        userProcessContainer = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Coffee Shop Management System");

        navigationPanel.setBackground(new java.awt.Color(238, 238, 238));
        navigationPanel.setPreferredSize(new java.awt.Dimension(260, 600));
        navigationPanel.setLayout(new java.awt.GridBagLayout());

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 16)); // NOI18N
        lblTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitle.setText("Coffee Shop Management System");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(35, 10, 30, 10);
        navigationPanel.add(lblTitle, gridBagConstraints);

        btnAddCustomerOrder.setText("Add Customer + Order");
        btnAddCustomerOrder.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddCustomerOrderActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 25, 12, 25);
        navigationPanel.add(btnAddCustomerOrder, gridBagConstraints);

        btnManageProducts.setText("Manage Products");
        btnManageProducts.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageProductsActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 25, 12, 25);
        navigationPanel.add(btnManageProducts, gridBagConstraints);

        btnSearchCustomers.setText("Search Customers");
        btnSearchCustomers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchCustomersActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 25, 12, 25);
        navigationPanel.add(btnSearchCustomers, gridBagConstraints);

        btnListOrders.setText("List Orders");
        btnListOrders.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnListOrdersActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 25, 20, 25);
        navigationPanel.add(btnListOrders, gridBagConstraints);

        userProcessContainer.setLayout(new java.awt.CardLayout());

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(navigationPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(userProcessContainer, javax.swing.GroupLayout.DEFAULT_SIZE, 740, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(navigationPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE)
            .addComponent(userProcessContainer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddCustomerOrderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddCustomerOrderActionPerformed
        AddCustomerOrderJPanel panel = new AddCustomerOrderJPanel(userProcessContainer, business);
        userProcessContainer.add("AddCustomerOrderJPanel", panel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnAddCustomerOrderActionPerformed

    private void btnManageProductsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageProductsActionPerformed
        ManageProductsJPanel panel = new ManageProductsJPanel(userProcessContainer, business);
        userProcessContainer.add("ManageProductsJPanel", panel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnManageProductsActionPerformed

    private void btnSearchCustomersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchCustomersActionPerformed
        SearchCustomersJPanel panel = new SearchCustomersJPanel(userProcessContainer, business);
        userProcessContainer.add("SearchCustomersJPanel", panel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnSearchCustomersActionPerformed

    private void btnListOrdersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnListOrdersActionPerformed
        ListOrdersJPanel panel = new ListOrdersJPanel(userProcessContainer, business);
        userProcessContainer.add("ListOrdersJPanel", panel);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.next(userProcessContainer);
    }//GEN-LAST:event_btnListOrdersActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MainJFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MainJFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MainJFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MainJFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MainJFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddCustomerOrder;
    private javax.swing.JButton btnListOrders;
    private javax.swing.JButton btnManageProducts;
    private javax.swing.JButton btnSearchCustomers;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel navigationPanel;
    private javax.swing.JPanel userProcessContainer;
    // End of variables declaration//GEN-END:variables
}
