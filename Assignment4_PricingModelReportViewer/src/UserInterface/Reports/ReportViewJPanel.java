package UserInterface.Reports;

import TheBusiness.Business.Business;
import TheBusiness.CustomerManagement.CustomerSummary;
import TheBusiness.ProductManagement.ProductSummary;
import TheBusiness.ProductManagement.ProductsReport;
import TheBusiness.Supplier.SupplierReport;
import TheBusiness.Supplier.SupplierSummary;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Code-defined Swing panel; no GUI Builder metadata is generated for this class. */
public class ReportViewJPanel extends JPanel {
    private Business business;
    private JPanel cardSequencePanel;
    private JPanel returnPanel;
    private JButton btnBack;
    private JComboBox<String> cmbReport;
    private JTable tblReport;
    private JLabel lblNote;

    public ReportViewJPanel(Business business) {
        this(business, null);
    }

    public ReportViewJPanel(Business business, JPanel cardSequencePanel) {
        this.business = business;
        this.cardSequencePanel = cardSequencePanel;
        setName("Reports");
        initializeComponents();
        loadSelectedReport();
    }

    public void setReturnPanel(JPanel panel) {
        returnPanel = panel;
        btnBack.setVisible(panel != null && cardSequencePanel != null);
        btnBack.setEnabled(panel != null && cardSequencePanel != null);
        if (panel != null) {
            btnBack.setToolTipText("Return to " + panel.getName());
        }
        loadSelectedReport();
        revalidate();
        repaint();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setBackground(new Color(245, 247, 250));
        Font textFont = getFont().deriveFont(Font.PLAIN, 13);
        JPanel heading = new JPanel(new BorderLayout(0, 8));
        heading.setOpaque(false);
        JLabel title = new JLabel("Pricing Model Reports");
        title.setFont(textFont.deriveFont(Font.BOLD, 18));
        title.setForeground(new Color(0, 85, 85));
        heading.add(title, BorderLayout.NORTH);
        JPanel selection = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        selection.setOpaque(false);
        JLabel label = new JLabel("Report:");
        label.setFont(textFont);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        cmbReport = new JComboBox<String>(new String[] {
            "Most Expensive Products", "Most Valuable Customers", "Supplier Report"
        });
        cmbReport.setName("cmbReport");
        cmbReport.setFont(textFont);
        label.setLabelFor(cmbReport);
        selection.add(label);
        selection.add(cmbReport);
        selection.add(javax.swing.Box.createHorizontalStrut(8));
        btnBack = new JButton("<< Back");
        btnBack.setName("btnBack");
        btnBack.setFont(textFont);
        btnBack.setMnemonic(java.awt.event.KeyEvent.VK_B);
        btnBack.setVisible(false);
        btnBack.setEnabled(false);
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                if (returnPanel != null && cardSequencePanel != null) {
                    ((java.awt.CardLayout) cardSequencePanel.getLayout())
                            .show(cardSequencePanel, returnPanel.getName());
                }
            }
        });
        selection.add(btnBack);
        heading.add(selection, BorderLayout.CENTER);
        add(heading, BorderLayout.NORTH);

        tblReport = new JTable(new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblReport.setName("tblReport");
        tblReport.setFont(textFont);
        tblReport.setForeground(new Color(31, 41, 55));
        tblReport.setBackground(Color.WHITE);
        tblReport.setSelectionBackground(new Color(204, 235, 231));
        tblReport.setSelectionForeground(new Color(31, 41, 55));
        tblReport.setRowHeight(24);
        DefaultTableCellRenderer headers = new DefaultTableCellRenderer();
        headers.setFont(textFont.deriveFont(Font.BOLD));
        headers.setForeground(Color.WHITE);
        headers.setBackground(new Color(0, 102, 102));
        headers.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        tblReport.getTableHeader().setFont(headers.getFont());
        tblReport.getTableHeader().setDefaultRenderer(headers);
        tblReport.setFillsViewportHeight(true);
        tblReport.setAutoCreateRowSorter(false);
        tblReport.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(tblReport), BorderLayout.CENTER);
        lblNote = new JLabel();
        lblNote.setName("lblNote");
        lblNote.setFont(textFont.deriveFont(12f));
        lblNote.setForeground(new Color(71, 85, 105));
        add(lblNote, BorderLayout.SOUTH);

        // Attach after all controls exist; construction does not fire an early reload.
        cmbReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbReportActionPerformed(evt);
            }
        });
    }

    private void cmbReportActionPerformed(java.awt.event.ActionEvent evt) {
        loadSelectedReport();
    }

    private void loadSelectedReport() {
        if (cmbReport.getSelectedIndex() == 0) {
            populateProductReport();
        } else if (cmbReport.getSelectedIndex() == 1) {
            populateCustomerReport();
        } else if (cmbReport.getSelectedIndex() == 2) {
            populateSupplierReport();
        }
        if (tblReport.getRowCount() > 0) {
            tblReport.scrollRectToVisible(tblReport.getCellRect(0, 0, true));
        }
    }

    private DefaultTableModel configureTable(String[] columns, int firstNumericColumn) {
        DefaultTableModel model = (DefaultTableModel) tblReport.getModel();
        model.setRowCount(0);
        model.setColumnIdentifiers(columns);
        tblReport.getTableHeader().setPreferredSize(new Dimension(0, 30));
        DefaultTableCellRenderer numbers = new DefaultTableCellRenderer();
        numbers.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c = 0; c < columns.length; c++) {
            int headerWidth = tblReport.getTableHeader().getFontMetrics(tblReport.getTableHeader().getFont())
                    .stringWidth(columns[c]) + 20;
            tblReport.getColumnModel().getColumn(c).setMinWidth(headerWidth);
            tblReport.getColumnModel().getColumn(c).setPreferredWidth(Math.max(160, headerWidth));
            if (c >= firstNumericColumn) {
                tblReport.getColumnModel().getColumn(c).setCellRenderer(numbers);
            }
        }
        return model;
    }

    private void populateProductReport() {
        DefaultTableModel model = configureTable(new String[] {
            "Product Name", "Supplier Name", "Product Price"
        }, 2);
        ProductsReport report = new ProductsReport(business);
        for (ProductSummary summary : report.getProductSummaries()) {
            model.addRow(new Object[] {summary.getProductName(), summary.getSupplierName(),
                String.format(Locale.US, "%,.2f", (double) summary.getProductPrice())});
        }
        lblNote.setText(model.getRowCount() + " products - Product Price uses catalog target price.");
    }

    private void populateCustomerReport() {
        DefaultTableModel model = configureTable(new String[] {
            "Customer Name", "Total Sales to Customer"
        }, 1);
        for (CustomerSummary summary : business.getCustomerDirectory()
                .generatCustomerPerformanceReport().getCustomerSummaries()) {
            model.addRow(new Object[] {summary.getCustomerName(),
                String.format(Locale.US, "%,.2f", (double) summary.getTotalSales())});
        }
        lblNote.setText(model.getRowCount() + " customers - Sales include Submitted orders only.");
    }

    private void populateSupplierReport() {
        DefaultTableModel model = configureTable(new String[] {
            "Supplier Name", "Total Sales", "Loyalty Score", "Average Spending per Customer", "Top 5 Sales Score"
        }, 1);
        // Wrap the longest heading so all five columns fit a practical desktop window.
        tblReport.getColumnModel().getColumn(3).setHeaderValue("<html>Average Spending<br>per Customer</html>");
        tblReport.getColumnModel().getColumn(3).setMinWidth(145);
        tblReport.getColumnModel().getColumn(3).setPreferredWidth(180);
        tblReport.getTableHeader().setPreferredSize(new Dimension(0, 44));
        SupplierReport report = new SupplierReport(business);
        for (SupplierSummary summary : report.getSupplierSummaries()) {
            model.addRow(new Object[] {summary.getSupplierName(),
                String.format(Locale.US, "%,.2f", (double) summary.getTotalSales()),
                String.format(Locale.US, "%.2f%%", summary.getLoyaltyScore() * 100),
                String.format(Locale.US, "%,.2f", summary.getAverageSpendingPerCustomer()),
                String.format(Locale.US, "%.2f%%", summary.getTop5SalesScore() * 100)});
        }
        lblNote.setText(model.getRowCount() + " suppliers - Loyalty and Top 5 Sales Score are percentages.");
    }
}
