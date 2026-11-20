package UserInterface.Reports;

import TheBusiness.Business.Business;
import TheBusiness.CustomerManagement.CustomerProfile;
import TheBusiness.CustomerManagement.CustomerSummary;
import TheBusiness.OrderManagement.Order;
import TheBusiness.ProductManagement.Product;
import TheBusiness.ProductManagement.ProductSummary;
import TheBusiness.ProductManagement.ProductsReport;
import TheBusiness.Supplier.Supplier;
import TheBusiness.Supplier.SupplierReport;
import TheBusiness.Supplier.SupplierSummary;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.TableColumn;

/** Main-based EDT checks; these do not establish native JFrame/Designer acceptance. */
public class ReportViewerAcceptanceTest {
    private static final String[] PRODUCT_COLUMNS = {"Product Name", "Supplier Name", "Product Price"};
    private static final String[] CUSTOMER_COLUMNS = {"Customer Name", "Total Sales to Customer"};
    private static final String[] SUPPLIER_COLUMNS = {"Supplier Name", "Total Sales", "Loyalty Score",
        "Average Spending per Customer", "Top 5 Sales Score"};

    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        SwingUtilities.invokeAndWait(new Runnable() {
            public void run() {
                verifyFixture();
                verifyEmptyBusiness();
            }
        });
        System.out.println("PASS: EDT viewer values, selection cycles, noneditability, empty reports and shared model");
    }

    private static void verifyFixture() {
        Business business = new Business("Viewer fixture");
        Supplier alpha = business.getSupplierDirectory().newSupplier("Alpha");
        Supplier beta = business.getSupplierDirectory().newSupplier("Beta");
        Supplier idle = business.getSupplierDirectory().newSupplier("Idle");
        Supplier free = business.getSupplierDirectory().newSupplier("FreeOnly");
        Product a1 = alpha.getProductCatalog().newProduct("A1", 0, 5000, 100);
        Product a2 = alpha.getProductCatalog().newProduct("A2", 0, 5000, 1234);
        Product b = beta.getProductCatalog().newProduct("B", 0, 5000, 250);
        idle.getProductCatalog().newProduct("I", 0, 5000, 400);
        Product f = free.getProductCatalog().newProduct("F", 0, 0, 0);
        CustomerProfile alice = business.getCustomerDirectory().newCustomerProfile(
                business.getPersonDirectory().newPerson("Alice"));
        CustomerProfile bob = business.getCustomerDirectory().newCustomerProfile(
                business.getPersonDirectory().newPerson("Bob"));
        CustomerProfile zero = business.getCustomerDirectory().newCustomerProfile(
                business.getPersonDirectory().newPerson("Zero"));
        Order first = business.getMasterOrderList().newOrder(alice);
        first.newOrderItem(a1, 20, 2);
        first.Submit();
        Order second = business.getMasterOrderList().newOrder(alice);
        second.newOrderItem(a2, 40, 2);
        second.newOrderItem(b, 100, 2);
        second.Submit();
        Order third = business.getMasterOrderList().newOrder(bob);
        third.newOrderItem(a1, 50, 2);
        third.Submit();
        Order fourth = business.getMasterOrderList().newOrder(zero);
        fourth.newOrderItem(f, 0, 1);
        fourth.Submit();

        ReportViewJPanel panel = new ReportViewJPanel(business);
        JComboBox<?> selector = (JComboBox<?>) find(panel, "cmbReport");
        JTable table = (JTable) find(panel, "tblReport");
        check(selector.getItemCount() == 3 && selector.getSelectedIndex() == 0, "Three reports, default products");
        check(selector.getItemAt(0).equals("Most Expensive Products")
                && selector.getItemAt(1).equals("Most Valuable Customers")
                && selector.getItemAt(2).equals("Supplier Report"), "Exact report choices");
        check(SwingUtilities.getAncestorOfClass(JScrollPane.class, table) != null, "Scrollable table");
        String[][] products = {{"A2", "Alpha", "1,234.00"}, {"I", "Idle", "400.00"},
            {"B", "Beta", "250.00"}, {"A1", "Alpha", "100.00"}, {"F", "FreeOnly", "0.00"}};
        String[][] customers = {{"Alice", "320.00"}, {"Bob", "100.00"}, {"Zero", "0.00"}};
        String[][] suppliers = {{"Alpha", "220.00", "66.67%", "110.00", "100.00%"},
            {"Beta", "200.00", "33.33%", "200.00", "100.00%"},
            {"Idle", "0.00", "0.00%", "0.00", "0.00%"}, {"FreeOnly", "0.00", "33.33%", "0.00", "0.00%"}};
        for (int cycle = 0; cycle < 2; cycle++) {
            selector.setSelectedIndex(0);
            verifyValues(table, PRODUCT_COLUMNS, products);
            check(((JLabel) find(panel, "lblNote")).getText().contains("target price"), "Target-price explanation");
            selector.setSelectedIndex(1);
            verifyValues(table, CUSTOMER_COLUMNS, customers);
            selector.setSelectedIndex(2);
            verifyValues(table, SUPPLIER_COLUMNS, suppliers);
            check(((JLabel) find(panel, "lblNote")).getText().contains("percentages"), "Score explanation");
            selector.setSelectedIndex(0);
            selector.setSelectedIndex(0);
            verifyValues(table, PRODUCT_COLUMNS, products);
        }
        // Component-level navigation only: the real JFrame linkage is reviewed separately.
        JPanel cards = new JPanel(new CardLayout());
        cards.add(panel, "Reports");
        cards.add(new JPanel(), "Other");
        selector.setSelectedIndex(2);
        ((CardLayout) cards.getLayout()).show(cards, "Other");
        ((CardLayout) cards.getLayout()).show(cards, "Reports");
        check(panel.isVisible() && selector.getSelectedIndex() == 2, "Same panel retains selection on return");
        verifyValues(table, SUPPLIER_COLUMNS, suppliers);
        check(business.getSalesVolume() == 420 && business.getMasterOrderList().getOrders().size() == 4
                && alice.getOrders().size() == 2 && business.getCustomerDirectory().getCustomerList().size() == 3,
                "No population or order mutation on selection/navigation");
        check(first.getOrderItems().get(0).getSelectedProduct() == a1
                && first.getOrderItems().get(0).getActualPrice() == 20
                && first.getOrderItems().get(0).getQuantity() == 2 && first.getStatus().equals("Submitted")
                && first.getOrderTotal() == 40 && a2.getTargetPrice() == 1234, "Original model state preserved");
        alpha.getProductCatalog().newProduct("Added", 0, 100, 50);
        selector.setSelectedIndex(0);
        check(table.getRowCount() == 6 && table.getValueAt(4, 0).equals("Added"),
                "Viewer reads the supplied Business rather than a replacement or cached report");
        System.out.println("Viewer fixture: exact 3/2/5 columns, values, grouping, percentages and repeated switching passed");
    }

    private static void verifyEmptyBusiness() {
        Business business = new Business("Empty viewer");
        ReportViewJPanel panel = new ReportViewJPanel(business);
        JComboBox<?> selector = (JComboBox<?>) find(panel, "cmbReport");
        JTable table = (JTable) find(panel, "tblReport");
        for (int i = 0; i < 3; i++) {
            selector.setSelectedIndex(i);
            verifyValues(table, i == 0 ? PRODUCT_COLUMNS : i == 1 ? CUSTOMER_COLUMNS : SUPPLIER_COLUMNS,
                    new String[0][]);
        }
        business.getSupplierDirectory().newSupplier("Empty supplier");
        selector.setSelectedIndex(2);
        verifyValues(table, SUPPLIER_COLUMNS,
                new String[][] {{"Empty supplier", "0.00", "0.00%", "0.00", "0.00%"}});
    }

    public static void verifyPopulatedBusiness(final Business business) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            public void run() {
                ReportViewJPanel panel = new ReportViewJPanel(business);
                JComboBox<?> selector = (JComboBox<?>) find(panel, "cmbReport");
                JTable table = (JTable) find(panel, "tblReport");
                for (int cycle = 0; cycle < 2; cycle++) {
                    selector.setSelectedIndex(0);
                    ArrayList<ProductSummary> products = new ProductsReport(business).getProductSummaries();
                    verifyStructure(table, PRODUCT_COLUMNS, 1500);
                    for (int r = 0; r < products.size(); r++) {
                        ProductSummary row = products.get(r);
                        check(table.getValueAt(r, 0).equals(row.getProductName())
                                && table.getValueAt(r, 1).equals(row.getSupplierName())
                                && table.getValueAt(r, 2).equals(String.format(Locale.US, "%,.2f", (double) row.getProductPrice())),
                                "Product view matches existing report at row " + r);
                    }
                    check(table.getValueAt(0, 2).equals("488.00") && table.getValueAt(1499, 2).equals("100.00"),
                            "Known highest and lowest product prices");
                    selector.setSelectedIndex(1);
                    verifyStructure(table, CUSTOMER_COLUMNS, 300);
                    ArrayList<CustomerSummary> customers = business.getCustomerDirectory()
                            .generatCustomerPerformanceReport().getCustomerSummaries();
                    double customerSales = 0;
                    for (int r = 0; r < customers.size(); r++) {
                        CustomerSummary row = customers.get(r);
                        check(table.getValueAt(r, 0).equals(row.getCustomerName())
                                && table.getValueAt(r, 1).equals(String.format(Locale.US, "%,.2f", (double) row.getTotalSales())),
                                "Customer view matches report at row " + r);
                        customerSales += Double.parseDouble(table.getValueAt(r, 1).toString().replace(",", ""));
                    }
                    check(customerSales == 2916400, "Displayed customer sales reconciliation");
                    selector.setSelectedIndex(2);
                    verifyStructure(table, SUPPLIER_COLUMNS, 50);
                    ArrayList<SupplierSummary> suppliers = new SupplierReport(business).getSupplierSummaries();
                    double supplierSales = 0;
                    for (int r = 0; r < suppliers.size(); r++) {
                        SupplierSummary row = suppliers.get(r);
                        String[] expected = {row.getSupplierName(), String.format(Locale.US, "%,.2f", (double) row.getTotalSales()),
                            String.format(Locale.US, "%.2f%%", row.getLoyaltyScore() * 100),
                            String.format(Locale.US, "%,.2f", row.getAverageSpendingPerCustomer()),
                            String.format(Locale.US, "%.2f%%", row.getTop5SalesScore() * 100)};
                        for (int c = 0; c < expected.length; c++) {
                            check(table.getValueAt(r, c).equals(expected[c]), "Supplier view value at row " + r);
                        }
                        if (r >= 30) {
                            check(table.getValueAt(r, 1).equals("0.00") && table.getValueAt(r, 2).equals("0.00%")
                                    && table.getValueAt(r, 3).equals("0.00") && table.getValueAt(r, 4).equals("0.00%"),
                                    "All 20 empty suppliers display valid zeros");
                        }
                        supplierSales += Double.parseDouble(table.getValueAt(r, 1).toString().replace(",", ""));
                    }
                    check(supplierSales == customerSales && business.getSalesVolume() == 2916400,
                            "Displayed supplier/customer/global sales reconcile");
                    selector.setSelectedIndex(0);
                    selector.setSelectedIndex(0);
                    verifyStructure(table, PRODUCT_COLUMNS, 1500);
                }
                verifyDesktopLayout(panel, selector, table);
                System.out.println("Generated viewer on EDT: Products 3/1500 -> Customers 2/300 -> Suppliers 5/50 -> Products; values verified");
            }
        });
    }

    private static void verifyDesktopLayout(JPanel panel, JComboBox<?> selector, JTable table) {
        JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, table);
        // Reproduce JTable.addNotify's header installation without creating a native JFrame.
        scroll.setColumnHeaderView(table.getTableHeader());
        int[][] sizes = {{730, 510}, {880, 600}, {1110, 750}};
        for (int[] size : sizes) {
            panel.setSize(size[0], size[1]);
            for (int report = 0; report < 3; report++) {
                selector.setSelectedIndex(report);
                layoutComponents(panel);
                check(table.getVisibleRect().y == 0, "Selecting a report returns to its highest-ranked row");
                check(table.getWidth() <= scroll.getViewport().getWidth(), "No horizontal overflow at desktop sizes");
                for (int c = 0; c < table.getColumnCount(); c++) {
                    TableColumn column = table.getColumnModel().getColumn(c);
                    Component header = table.getTableHeader().getDefaultRenderer().getTableCellRendererComponent(
                            table, column.getHeaderValue(), false, false, -1, c);
                    check(header.getPreferredSize().width <= column.getWidth()
                            && header.getPreferredSize().height <= table.getTableHeader().getHeight(),
                            "Header fits its column and header row");
                    if (table.getRowCount() > 0) {
                        Component value = table.prepareRenderer(table.getCellRenderer(0, c), 0, c);
                        check(value.getPreferredSize().width <= column.getWidth(), "Representative values fit");
                    }
                }
                JLabel note = (JLabel) find(panel, "lblNote");
                check(note.getPreferredSize().width <= note.getWidth(), "Report explanation is not clipped");
                java.awt.Point point = SwingUtilities.convertPoint(selector.getParent(), selector.getLocation(), panel);
                check(point.x >= 0 && point.x + selector.getWidth() <= panel.getWidth()
                        && point.y + selector.getHeight() < scroll.getY(), "Selector stays above table and inside panel");
                int last = table.getRowCount() - 1;
                table.scrollRectToVisible(table.getCellRect(last, 0, true));
                check(table.getVisibleRect().intersects(table.getCellRect(last, 0, true)), "Final record is scrollable");
            }
        }
        System.out.println("Desktop layout: all three reports at 730x510, 880x600, 1110x750; headers, values, footer and scrolling passed");
    }

    private static void layoutComponents(Container parent) {
        parent.doLayout();
        for (Component child : parent.getComponents()) {
            if (child instanceof Container) {
                layoutComponents((Container) child);
            }
        }
    }

    private static void verifyValues(JTable table, String[] columns, String[][] rows) {
        verifyStructure(table, columns, rows.length);
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < columns.length; c++) {
                check(rows[r][c].equals(table.getValueAt(r, c)), "Known display value at " + r + "," + c);
            }
        }
    }

    private static void verifyStructure(JTable table, String[] columns, int rows) {
        check(SwingUtilities.isEventDispatchThread(), "Swing checks must run on EDT");
        check(table.getColumnCount() == columns.length && table.getRowCount() == rows, "No stale columns/rows");
        check(table.getRowSorter() == null && !table.getAutoCreateRowSorter(), "Preserve numeric report ordering");
        for (int c = 0; c < columns.length; c++) {
            check(table.getColumnName(c).equals(columns[c]), "Exact column heading");
            for (int r = 0; r < rows; r++) {
                check(!table.isCellEditable(r, c), "Every cell must be noneditable");
            }
        }
    }

    private static Component find(Container root, String name) {
        for (Component component : root.getComponents()) {
            if (name.equals(component.getName())) {
                return component;
            }
            if (component instanceof Container) {
                Component nested = find((Container) component, name);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
