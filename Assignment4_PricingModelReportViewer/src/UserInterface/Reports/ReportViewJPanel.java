package UserInterface.Reports;

import TheBusiness.Business.Business;
import TheBusiness.CustomerManagement.CustomerSummary;
import TheBusiness.ProductManagement.ProductSummary;
import TheBusiness.ProductManagement.ProductsReport;
import TheBusiness.Supplier.SupplierReport;
import TheBusiness.Supplier.SupplierSummary;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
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
    private JComboBox<String> cmbReport;
    private JTable tblReport;
    private JLabel lblNote;

    public ReportViewJPanel(Business business) {
        this.business = business;
        initializeComponents();
        loadSelectedReport();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel heading = new JPanel(new BorderLayout(0, 8));
        JLabel title = new JLabel("Pricing Model Reports");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16));
        heading.add(title, BorderLayout.NORTH);
        JPanel selection = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JLabel label = new JLabel("Report:");
        cmbReport = new JComboBox<String>(new String[] {
            "Most Expensive Products", "Most Valuable Customers", "Supplier Report"
        });
        cmbReport.setName("cmbReport");
        label.setLabelFor(cmbReport);
        selection.add(label);
        selection.add(cmbReport);
        heading.add(selection, BorderLayout.CENTER);
        add(heading, BorderLayout.NORTH);

        tblReport = new JTable(new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblReport.setName("tblReport");
        tblReport.setRowHeight(24);
        tblReport.setFillsViewportHeight(true);
        tblReport.setAutoCreateRowSorter(false);
        tblReport.getTableHeader().setReorderingAllowed(false);
        add(new JScrollPane(tblReport), BorderLayout.CENTER);
        lblNote = new JLabel();
        lblNote.setName("lblNote");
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
    }

    private DefaultTableModel configureTable(String[] columns, int firstNumericColumn) {
        DefaultTableModel model = (DefaultTableModel) tblReport.getModel();
        model.setRowCount(0);
        model.setColumnIdentifiers(columns);
        DefaultTableCellRenderer numbers = new DefaultTableCellRenderer();
        numbers.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c = 0; c < columns.length; c++) {
            tblReport.getColumnModel().getColumn(c).setPreferredWidth(160);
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
        tblReport.getColumnModel().getColumn(3).setMinWidth(210);
        tblReport.getColumnModel().getColumn(3).setPreferredWidth(230);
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
