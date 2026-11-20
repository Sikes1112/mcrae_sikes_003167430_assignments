package UserInterface.Main;

import TheBusiness.Business.Business;
import TheBusiness.CustomerManagement.CustomerProfile;
import TheBusiness.OrderManagement.Order;
import TheBusiness.OrderManagement.OrderItem;
import TheBusiness.ProductManagement.Product;
import TheBusiness.SalesManagement.SalesPersonProfile;
import TheBusiness.Supplier.Supplier;
import UserInterface.Main.WorkSpaceProfiles.MarketingManagerWorkAreaJPanel1;
import UserInterface.Main.WorkSpaceProfiles.OrderManagement.ProcessOrder;
import UserInterface.Main.WorkSpaceProfiles.SalesPersonWorkAreaJPanel;
import UserInterface.ProductManagement.ManageSuppliersJPanel;
import UserInterface.Reports.ReportViewJPanel;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.HeadlessException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Focused Batch 9 checks on the EDT; dialog display still requires native acceptance. */
public class LegacyUIAcceptanceTest {
    public static void main(final String[] args) throws Exception {
        UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        SwingUtilities.invokeAndWait(new Runnable() {
            public void run() {
                if (args.length == 0 || args[0].equals("controls")) verifyControls();
                if (args.length == 0 || args[0].equals("catalogs")) verifyCatalogs();
                if (args.length == 0 || args[0].equals("orders")) verifyOrderWorkflow();
                if (args.length == 0 || args[0].equals("ownership")) verifyExistingDraftOwnership();
                System.out.println("PASS: Batch 9 controls, catalogs, draft ownership, registration and ten-item limit");
            }
        });
    }

    private static void verifyControls() {
        Business business = ConfigureABusiness.initialize();
        JPanel cards = new JPanel(new CardLayout());
        ReportViewJPanel reports = new ReportViewJPanel(business, cards);
        cards.add("Reports", reports);
        SalesPersonWorkAreaJPanel sales = new SalesPersonWorkAreaJPanel(business, salesperson(business), cards, reports);
        cards.add("Sales", sales);
        MarketingManagerWorkAreaJPanel1 marketing = new MarketingManagerWorkAreaJPanel1(business, cards, reports);
        cards.add("Marketing", marketing);
        show(cards, "Sales");
        informationalClick(button(sales, "Manage Profile"));
        informationalClick(button(sales, "Review Comission"));
        check(visible(cards) == sales && cards.getComponentCount() == 3, "Sales feedback retains its screen and cards");
        button(sales, "Review Order Status History").doClick(0);
        JPanel history = visible(cards);
        informationalClick(button(history, "Next >>"));
        check(visible(cards) == history, "History feedback retains the history screen");
        button(history, "<< Back").doClick(0);
        check(visible(cards) == sales, "History Back remains available after feedback");
        show(cards, "Marketing");
        informationalClick(button(marketing, "Manage Prices"));
        check(visible(cards) == marketing && cards.getComponentCount() == 3, "Marketing feedback retains its screen and cards");
        check(business.getMasterOrderList().getOrders().size() == 600 && submittedSales(business) == 2916400,
                "Informational controls do not change orders or submitted sales");
        System.out.println("Controls: all four enabled; clicks reach JOptionPane and preserve navigation/model");
    }

    private static void informationalClick(JButton button) {
        check(button.isEnabled(), "Placeholder must be enabled");
        boolean messageAttempted = false;
        try {
            button.doClick(0);
        } catch (HeadlessException ex) {
            // A real dialog cannot be displayed headlessly. Verify the actual handler reaches it.
            for (StackTraceElement frame : ex.getStackTrace()) {
                if (frame.getClassName().equals("javax.swing.JOptionPane")
                        && frame.getMethodName().equals("showMessageDialog")) messageAttempted = true;
            }
        }
        check(messageAttempted, "Headless click must attempt informational feedback, not an inert/blanking action");
    }

    private static void verifyCatalogs() {
        Business business = ConfigureABusiness.initialize();
        JPanel cards = new JPanel(new CardLayout());
        JPanel parent = new JPanel(); parent.setName("Marketing"); cards.add("Marketing", parent);
        for (int repeat = 0; repeat < 2; repeat++) {
            ManageSuppliersJPanel channels = new ManageSuppliersJPanel(business, cards, parent);
            cards.add("Suppliers", channels); show(cards, "Suppliers");
            checkCatalog(channels, business, 0);
            channels.initializeTable();
            checkCatalog(channels, business, 0);
            cycleSuppliers(channels, business);
            button(channels, "Next >>").doClick(0);
            check(visible(cards) == channels, "No selection does not open product detail");
            table(channels).setRowSelectionInterval(7, 7);
            Product chosen = (Product) table(channels).getValueAt(7, 0);
            button(channels, "Next >>").doClick(0);
            JPanel detail = visible(cards);
            check(detail.getName().equals("ProductDetail") && containsText(detail, chosen.toString()),
                    "Selected catalog product reaches its detail screen");
            button(detail, "<< Back").doClick(0);
            check(visible(cards) == channels, "Product detail returns to its catalog");
            button(channels, "<< Back").doClick(0);
            check(visible(cards) == parent && cards.getComponentCount() == 1, "Catalog branch cleans up on Back");

            ProcessOrder editor = new ProcessOrder(business, business.getCustomerDirectory().getCustomerList().get(0),
                    salesperson(business), cards, parent);
            cards.add("ProcessOrder", editor); show(cards, "ProcessOrder");
            checkCatalog(editor, business, 0);
            cycleSuppliers(editor, business);
            button(editor, "X Cancel").doClick(0);
            check(cards.getComponentCount() == 1, "Empty editor closes without accumulating cards");
        }
        check(business.getMasterOrderList().getOrders().size() == 600 && business.getSalesVolume() == 2916400,
                "Repeated catalog navigation does not mutate the model");
        System.out.println("Catalogs: both screens, all 50 suppliers, repeat selections/reopening; 50 unique rows or zero");
    }

    private static void cycleSuppliers(JPanel panel, Business business) {
        JComboBox<?> suppliers = combo(panel);
        for (int i = 0; i < 50; i++) {
            suppliers.setSelectedIndex(i);
            checkCatalog(panel, business, i);
            suppliers.setSelectedIndex(i);
            checkCatalog(panel, business, i);
        }
        suppliers.setSelectedIndex(0);
        checkCatalog(panel, business, 0);
    }

    private static void checkCatalog(JPanel panel, Business business, int supplierIndex) {
        JTable table = table(panel);
        Supplier supplier = business.getSupplierDirectory().getSuplierList().get(supplierIndex);
        ArrayList<Product> expected = supplier.getProductCatalog().getProductList();
        check(expected.size() == (supplierIndex < 30 ? 50 : 0), "Underlying catalog remains unchanged");
        check(table.getRowCount() == expected.size(), "Exactly one row per catalog product");
        ArrayList<Product> seen = new ArrayList<Product>();
        for (int i = 0; i < table.getRowCount(); i++) {
            Product product = (Product) table.getValueAt(i, 0);
            check(product == expected.get(i) && !seen.contains(product), "Correct unique catalog references and order");
            seen.add(product);
        }
    }

    private static void verifyOrderWorkflow() {
        Business business = ConfigureABusiness.initialize();
        CustomerProfile customer = business.getCustomerDirectory().getCustomerList().get(0);
        CustomerProfile otherCustomer = business.getCustomerDirectory().getCustomerList().get(1);
        int customerOrders = customer.getOrders().size();
        int otherOrders = otherCustomer.getOrders().size();
        JPanel cards = new JPanel(new CardLayout());
        ReportViewJPanel reports = new ReportViewJPanel(business, cards); cards.add("Reports", reports);
        SalesPersonWorkAreaJPanel sales = new SalesPersonWorkAreaJPanel(business, salesperson(business), cards, reports);
        cards.add("Sales", sales); show(cards, "Sales");
        textField(sales).setText("Customer 001");
        for (String close : new String[] {"X Cancel", "Submit"}) {
            button(sales, "Serve Customers").doClick(0);
            JPanel empty = visible(cards);
            check(business.getMasterOrderList().getOrders().size() == 600, "Opening creates no empty registered order");
            button(empty, "Add").doClick(0);
            check(business.getMasterOrderList().getOrders().size() == 600, "Invalid Add creates no order");
            button(empty, close).doClick(0);
            check(visible(cards) == sales && customer.getOrders().size() == customerOrders, "Empty close preserves registration");
        }
        button(sales, "Serve Customers").doClick(0); JPanel editor = visible(cards);
        table(editor).setRowSelectionInterval(0, 0); button(editor, "Add").doClick(0);
        Order draft = business.getMasterOrderList().getOrders().get(600);
        check(draft.getCustomer() == customer && draft.getStatus() == null && draft.getOrderItems().size() == 1,
                "First Add creates the intended customer's draft");
        check(customer.getOrders().size() == customerOrders + 1 && otherCustomer.getOrders().size() == otherOrders,
                "First Add registers with only the correct customer");
        check(submittedSales(business) == 2916400, "Draft is excluded from submitted sales");

        // Changing customers replaces the editor, but must preserve its registered draft for reopening.
        show(cards, "Sales"); textField(sales).setText("Customer 002"); button(sales, "Serve Customers").doClick(0);
        check(visible(cards) != editor && business.getMasterOrderList().getOrders().size() == 601,
                "Changing customers does not create another order");
        show(cards, "Sales"); textField(sales).setText("Customer 001"); button(sales, "Serve Customers").doClick(0);
        editor = visible(cards);
        check(itemsTable(editor).getRowCount() == 1 && itemsTable(editor).getValueAt(0, 1).equals("1000"),
                "Reopened editor displays the original draft item and price");
        check(business.getMasterOrderList().getOrders().size() == 601, "Reopening does not register a duplicate");
        reports.setReturnPanel(editor); show(cards, "Reports"); button(reports, "<< Back").doClick(0);
        check(visible(cards) == editor, "Reports Back restores the draft editor");

        // The frame replaces role cards when profiles change; rebuilding the workspace must still resume the draft.
        cards.removeAll(); cards.add("Reports", reports);
        sales = new SalesPersonWorkAreaJPanel(business, salesperson(business), cards, reports);
        cards.add("Sales", sales); show(cards, "Sales"); textField(sales).setText("Customer 001");
        button(sales, "Serve Customers").doClick(0); editor = visible(cards);
        check(itemsTable(editor).getRowCount() == 1, "Draft survives workspace reconstruction");
        table(editor).setRowSelectionInterval(0, 0);
        for (int i = 2; i <= 10; i++) {
            button(editor, "Add").doClick(0);
            check(draft.getOrderItems().size() == i && itemsTable(editor).getRowCount() == i,
                    "Multiple Adds use the same order and show every line");
        }
        show(cards, "Sales"); textField(sales).setText("Customer 002"); button(sales, "Serve Customers").doClick(0);
        show(cards, "Sales"); textField(sales).setText("Customer 001"); button(sales, "Serve Customers").doClick(0);
        editor = visible(cards);
        check(itemsTable(editor).getRowCount() == 10 && business.getMasterOrderList().getOrders().size() == 601,
                "Reopening a full draft preserves all ten items without another registration");
        table(editor).setRowSelectionInterval(0, 0);
        JButton add = button(editor, "Add");
        check(!add.isEnabled() && add.getToolTipText().contains("ten-item"), "Add disabled with explanation at ten items");
        ArrayList<OrderItem> originalItems = new ArrayList<OrderItem>(draft.getOrderItems());
        int productSales = draft.getOrderItems().get(0).getSelectedProduct().getSalesVolume();
        add.doClick(0);
        // Also cover a queued action that reaches the handler after Add becomes disabled.
        for (ActionListener listener : add.getActionListeners()) listener.actionPerformed(new ActionEvent(add, 0, "Add"));
        check(draft.getOrderItems().equals(originalItems) && draft.getOrderTotal() == 10000
                && draft.getOrderItems().get(0).getSelectedProduct().getSalesVolume() == productSales,
                "Eleventh Add leaves all ten lines, totals and product history unchanged");
        boolean rejected = false;
        try { draft.newOrderItem(draft.getOrderItems().get(0).getSelectedProduct(), 1000, 1); }
        catch (IllegalArgumentException expected) { rejected = true; }
        check(rejected && draft.getOrderItems().equals(originalItems), "Model ten-item validation remains intact");
        button(editor, "X Cancel").doClick(0);
        check(visible(cards) == sales && editor.getParent() == null && "Cancelled".equals(draft.getStatus()),
                "Cancel closes the editor and finalizes the draft as cancelled");
        check(draft.getOrderItems().equals(originalItems) && customer.getOrders().contains(draft)
                && business.getMasterOrderList().getOrders().size() == 601 && submittedSales(business) == 2916400,
                "Cancelled history is retained, never submitted or left as an open draft");

        button(sales, "Serve Customers").doClick(0); editor = visible(cards);
        check(itemsTable(editor).getRowCount() == 0 && button(editor, "Add").isEnabled(), "New editor does not reopen cancelled order");
        table(editor).setRowSelectionInterval(1, 1); button(editor, "Add").doClick(0); button(editor, "Add").doClick(0);
        Order submitted = business.getMasterOrderList().getOrders().get(601);
        button(editor, "Submit").doClick(0); button(editor, "Submit").doClick(0);
        check(visible(cards) == sales && "Submitted".equals(submitted.getStatus()) && submitted.getCustomer() == customer,
                "Submit processes the intended order and returns to Sales");
        check(business.getMasterOrderList().getOrders().size() == 602 && customer.getOrders().size() == customerOrders + 2
                && submittedSales(business) == 2918400 && "Cancelled".equals(draft.getStatus()),
                "Submit does not duplicate registration or alter earlier cancelled data");
        button(sales, "Serve Customers").doClick(0); editor = visible(cards);
        check(itemsTable(editor).getRowCount() == 0 && business.getMasterOrderList().getOrders().size() == 602,
                "Reopening after Submit leaves submitted data intact and creates no empty order");
        button(editor, "X Cancel").doClick(0);
        System.out.println("Orders: entry/empty close 600; first Add 601; resume 601; Cancel retains Cancelled; next Submit 602 once");
    }

    private static void verifyExistingDraftOwnership() {
        Business business = ConfigureABusiness.initialize();
        CustomerProfile customer = business.getCustomerDirectory().getCustomerList().get(0);
        CustomerProfile otherCustomer = business.getCustomerDirectory().getCustomerList().get(1);
        SalesPersonProfile sales = salesperson(business);
        SalesPersonProfile otherSales = business.getSalesPersonDirectory().newSalesPersonProfile(
                business.getPersonDirectory().newPerson("Other salesperson"));
        Product product = business.getSupplierDirectory().getSuplierList().get(0).getProductCatalog().getProductList().get(0);
        Order otherSalesDraft = business.getMasterOrderList().newOrder(customer, otherSales);
        otherSalesDraft.newOrderItem(product, 91, 2);
        Order otherCustomerDraft = business.getMasterOrderList().newOrder(otherCustomer, sales);
        otherCustomerDraft.newOrderItem(product, 92, 3);
        Order intended = business.getMasterOrderList().newOrder(customer, sales);
        intended.newOrderItem(product, 93, 4); intended.newOrderItem(product, 94, 5);
        JPanel cards = new JPanel(new CardLayout()); JPanel parent = new JPanel(); parent.setName("Sales"); cards.add("Sales", parent);
        ProcessOrder editor = new ProcessOrder(business, customer, sales, cards, parent); cards.add("ProcessOrder", editor);
        JTable items = itemsTable(editor);
        check(items.getRowCount() == 2 && items.getValueAt(0, 1).equals("93") && items.getValueAt(1, 2).equals("5"),
                "Existing draft preserves all stored prices and quantities");
        button(editor, "Submit").doClick(0);
        check("Submitted".equals(intended.getStatus()) && otherSalesDraft.getStatus() == null
                && otherCustomerDraft.getStatus() == null && business.getMasterOrderList().getOrders().size() == 603,
                "Only matching customer/salesperson draft is resumed and submitted");
        CustomerProfile thirdCustomer = business.getCustomerDirectory().getCustomerList().get(2);
        Order emptyDraft = business.getMasterOrderList().newOrder(thirdCustomer, sales);
        editor = new ProcessOrder(business, thirdCustomer, sales, cards, parent); cards.add("ProcessOrder", editor);
        check(itemsTable(editor).getRowCount() == 0 && business.getMasterOrderList().getOrders().size() == 604,
                "An explicitly registered empty draft is preserved without another registration");
        table(editor).setRowSelectionInterval(0, 0); button(editor, "Add").doClick(0);
        check(emptyDraft.getOrderItems().size() == 1 && business.getMasterOrderList().getOrders().size() == 604,
                "First Add reuses the existing intentional empty draft");
        button(editor, "X Cancel").doClick(0);
        check("Cancelled".equals(emptyDraft.getStatus()), "Cancel also closes an explicitly registered draft");
        System.out.println("Ownership: other customer/salesperson drafts untouched; existing item prices and quantities preserved");
    }

    private static SalesPersonProfile salesperson(Business business) {
        return (SalesPersonProfile) business.getUserAccountDirectory().AuthenticateUser("Sales", "XXXX").getAssociatedPersonProfile();
    }
    private static long submittedSales(Business business) {
        long result = 0;
        for (Order order : business.getMasterOrderList().getOrders()) if ("Submitted".equals(order.getStatus())) {
            for (OrderItem item : order.getOrderItems()) result += (long) item.getActualPrice() * item.getQuantity();
        }
        return result;
    }
    private static void show(JPanel cards, String name) { ((CardLayout) cards.getLayout()).show(cards, name); }
    private static JPanel visible(JPanel cards) {
        for (Component c : cards.getComponents()) if (c.isVisible()) return (JPanel) c;
        throw new AssertionError("No visible card");
    }
    private static JButton button(Container root, String text) {
        for (Component c : root.getComponents()) {
            if (c instanceof JButton && text.equals(((JButton) c).getText())) return (JButton) c;
            if (c instanceof Container) { JButton b = button((Container) c, text); if (b != null) return b; }
        }
        return null;
    }
    private static JTable table(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JTable) return (JTable) c;
            if (c instanceof Container) { JTable t = table((Container) c); if (t != null) return t; }
        }
        return null;
    }
    private static JTable itemsTable(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JTable && ((JTable) c).getColumnName(0).equals("Product")) return (JTable) c;
            if (c instanceof Container) { JTable t = itemsTable((Container) c); if (t != null) return t; }
        }
        return null;
    }
    private static JComboBox<?> combo(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JComboBox) return (JComboBox<?>) c;
            if (c instanceof Container) { JComboBox<?> box = combo((Container) c); if (box != null) return box; }
        }
        return null;
    }
    private static JTextField textField(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JTextField) return (JTextField) c;
            if (c instanceof Container) { JTextField field = textField((Container) c); if (field != null) return field; }
        }
        return null;
    }
    private static boolean containsText(Container root, String text) {
        for (Component c : root.getComponents()) {
            if (c instanceof JTextField && text.equals(((JTextField) c).getText())) return true;
            if (c instanceof Container && containsText((Container) c, text)) return true;
        }
        return false;
    }
    private static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
}
