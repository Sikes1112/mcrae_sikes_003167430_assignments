package UserInterface.Main;

import TheBusiness.Business.Business;
import TheBusiness.OrderManagement.Order;
import TheBusiness.OrderManagement.OrderItem;
import TheBusiness.ProductManagement.Product;
import TheBusiness.Supplier.Supplier;
import TheBusiness.CustomerManagement.CustomerProfile;
import TheBusiness.SalesManagement.SalesPersonProfile;
import UserInterface.Main.WorkSpaceProfiles.SalesPersonWorkAreaJPanel;
import UserInterface.Main.WorkSpaceProfiles.MarketingManagerWorkAreaJPanel1;
import UserInterface.Reports.ReportViewJPanel;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Real JPanel handlers on the EDT; native JFrame/login interaction is a separate manual check. */
public class NavigationAcceptanceTest {
    public static void main(final String[] args) throws Exception {
        UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        SwingUtilities.invokeAndWait(new Runnable() {
            public void run() {
                Business business = ConfigureABusiness.initialize();
                String before = snapshot(business);
                JPanel cards = new JPanel(new CardLayout());
                ReportViewJPanel reports = new ReportViewJPanel(business, cards);
                cards.add("Reports", reports);
                JButton back = button(reports, "<< Back");
                check(!back.isVisible() && !back.isEnabled(), "Startup/root report has no meaningless Back");
                SalesPersonProfile person = (SalesPersonProfile) business.getUserAccountDirectory()
                        .AuthenticateUser("Sales", "XXXX").getAssociatedPersonProfile();
                SalesPersonWorkAreaJPanel sales = new SalesPersonWorkAreaJPanel(business, person, cards, reports);
                cards.add(sales.getName(), sales);
                MarketingManagerWorkAreaJPanel1 marketing = new MarketingManagerWorkAreaJPanel1(business, cards, reports);
                cards.add(marketing.getName(), marketing);
                JPanel unrelated = new JPanel(); unrelated.setName("Unrelated"); cards.add("Unrelated", unrelated);

                show(cards, "Sales");
                check(button(sales, "Manage Profile").isEnabled() && button(sales, "Review Comission").isEnabled(),
                        "Placeholder controls are available for informational feedback");
                textField(sales).setText("Missing customer");
                button(sales, "Serve Customers").doClick(0);
                check(visible(cards) == sales, "Unknown customer leaves the parent visible");
                textField(sales).setText("Customer 001");
                for (int repeat = 0; repeat < 2; repeat++) {
                    button(sales, "Serve Customers").doClick(0);
                    JPanel editor = visible(cards);
                    check(editor.getName().equals("ProcessOrder"), "Correct order screen");
                    int count = cards.getComponentCount();
                    show(cards, "Sales"); button(sales, "Serve Customers").doClick(0);
                    check(visible(cards) == editor && cards.getComponentCount() == count, "Reuse open editor");
                    render(editor, args, "order-editor");
                    reports.setReturnPanel(editor); show(cards, "Reports");
                    check(back.isVisible() && back.isFocusable() && back.getMnemonic() == java.awt.event.KeyEvent.VK_B,
                            "Contextual Back is visible, focusable and has a mnemonic");
                    ((JComboBox<?>) find(reports, "cmbReport")).setSelectedIndex(2);
                    render(reports, args, "reports-contextual-back");
                    back.doClick(0);
                    check(visible(cards) == editor, "Reports returns to the exact editor");
                    button(editor, repeat == 0 ? "X Cancel" : "Submit").doClick(0);
                    check(visible(cards) == sales && editor.getParent() == null, "Empty Cancel/Submit returns to Sales");
                }
                button(sales, "Review Order Status History").doClick(0);
                JPanel history = visible(cards);
                check(history.getName().equals("SalesOrders") && button(history, "Next >>").isEnabled(), "History/placeholder Next feedback is available");
                show(cards, "Sales"); button(sales, "Review Order Status History").doClick(0);
                check(visible(cards) == history, "Reuse open history panel");
                button(history, "<< Back").doClick(0);
                check(visible(cards) == sales, "History Back returns to Sales, not another card");
                button(sales, "Performance Reports").doClick(0);
                check(visible(cards) == reports && back.isVisible(), "Sales reports button works");
                back.doClick(0); check(visible(cards) == sales, "Reports Back returns to Sales");

                show(cards, "Marketing");
                check(button(marketing, "Manage Prices").isEnabled(), "Price placeholder feedback is available");
                render(marketing, args, "marketing-workarea");
                for (int repeat = 0; repeat < 2; repeat++) {
                    button(marketing, "Manage Markets").doClick(0);
                    JPanel markets = visible(cards);
                    check(markets.getName().equals("ManageBusiness"), "Existing Markets destination retained");
                    show(cards, "Marketing"); button(marketing, "Manage Markets").doClick(0);
                    check(visible(cards) == markets, "Reuse open Markets panel");
                    button(markets, "Next >>").doClick(0);
                    JPanel detail = visible(cards);
                    check(detail.getName().equals("BusinessDetail"), "Business detail reachable");
                    button(detail, "<< Back").doClick(0);
                    check(visible(cards) == markets, "Business detail Back returns to its parent");
                    button(markets, "<< Back").doClick(0);
                    check(visible(cards) == marketing, "Markets Back no longer reaches a blank area");
                    button(marketing, "Manage Channels").doClick(0);
                    JPanel suppliers = visible(cards);
                    check(suppliers.getName().equals("Suppliers"), "Existing Channels destination retained");
                    button(suppliers, "Next >>").doClick(0);
                    check(visible(cards) == suppliers, "Next without a product stays on its parent");
                    JTable catalog = table(suppliers);
                    catalog.setRowSelectionInterval(0, 0);
                    button(suppliers, "Next >>").doClick(0);
                    JPanel product = visible(cards);
                    check(product.getName().equals("ProductDetail"), "Product detail reachable via selected row");
                    render(product, args, "product-detail");
                    reports.setReturnPanel(product); show(cards, "Reports"); back.doClick(0);
                    check(visible(cards) == product, "Reports restores exact product detail");
                    button(product, "<< Back").doClick(0);
                    check(visible(cards) == suppliers, "Product detail Back reaches Suppliers");
                    button(suppliers, "<< Back").doClick(0);
                    check(visible(cards) == marketing, "Suppliers Back reaches Marketing");
                    check(cards.getComponentCount() == 4, "Closed children do not accumulate");
                }
                // Re-login can expose a parent while its detail is retained; closing that branch must remove both.
                button(marketing, "Manage Markets").doClick(0);
                JPanel branch = visible(cards); button(branch, "Next >>").doClick(0);
                JPanel retained = visible(cards);
                show(cards, "Marketing"); button(marketing, "Manage Markets").doClick(0);
                button(branch, "<< Back").doClick(0);
                check(retained.getParent() == null && cards.getComponentCount() == 4, "No orphan business detail");
                button(marketing, "Manage Channels").doClick(0);
                branch = visible(cards); table(branch).setRowSelectionInterval(0, 0);
                button(branch, "Next >>").doClick(0); retained = visible(cards);
                show(cards, "Marketing"); button(marketing, "Manage Channels").doClick(0);
                button(branch, "<< Back").doClick(0);
                check(retained.getParent() == null && cards.getComponentCount() == 4, "No orphan product detail");
                button(marketing, "Performance Reports").doClick(0);
                check(visible(cards) == reports, "Marketing reports button works");
                back.doClick(0); check(visible(cards) == marketing, "Reports Back reaches Marketing");
                show(cards, "Reports");
                JComboBox<?> selector = (JComboBox<?>) find(reports, "cmbReport");
                JTable reportTable = table(reports);
                int[] rows = {1500, 300, 50, 1500}; int[] choices = {0, 1, 2, 0};
                for (int i = 0; i < choices.length; i++) {
                    selector.setSelectedIndex(choices[i]);
                    check(reportTable.getRowCount() == rows[i], "Full report population retained");
                    check(!reportTable.isCellEditable(0, 0), "Reports remain noneditable");
                    reports.setReturnPanel(marketing); show(cards, "Reports"); back.doClick(0);
                    button(marketing, "Performance Reports").doClick(0);
                    check(selector.getSelectedIndex() == choices[i] && reportTable.getRowCount() == rows[i], "Selection preserved on return");
                }
                reports.setReturnPanel(null);
                check(!back.isVisible(), "Cleared/root context hides Back");
                check(before.equals(snapshot(business)) && business.getSalesVolume() == 2916400,
                        "Pure navigation preserves the entire populated model");
                System.out.println("Pure navigation: same model snapshot, 600 orders and sales=2916400 preserved");
                render(sales, args, "sales-workarea");
                verifyExplicitOrderActions();
                System.out.println("PASS: every reachable child Back/Cancel/Submit, contextual Reports Back, repeat reuse, placeholders and model preservation");
            }
        });
    }

    private static void verifyExplicitOrderActions() {
        Business business = ConfigureABusiness.initialize();
        JPanel cards = new JPanel(new CardLayout());
        ReportViewJPanel reports = new ReportViewJPanel(business, cards); cards.add("Reports", reports);
        SalesPersonProfile person = (SalesPersonProfile) business.getUserAccountDirectory()
                .AuthenticateUser("Sales", "XXXX").getAssociatedPersonProfile();
        SalesPersonWorkAreaJPanel sales = new SalesPersonWorkAreaJPanel(business, person, cards, reports);
        cards.add("Sales", sales); show(cards, "Sales"); textField(sales).setText("Customer 001");
        for (int i = 0; i < 2; i++) {
            button(sales, "Serve Customers").doClick(0); JPanel editor = visible(cards);
            table(editor).setRowSelectionInterval(0, 0); button(editor, "Add").doClick(0);
            check(business.getMasterOrderList().getOrders().size() == 601 + i, "Only explicit Add registers an order");
            Order order = business.getMasterOrderList().getOrders().get(600 + i);
            reports.setReturnPanel(editor); show(cards, "Reports");
            button(reports, "<< Back").doClick(0);
            check(visible(cards) == editor && order.getOrderItems().size() == 1 && order.getStatus() == null,
                    "A real draft and its editor survive Reports/Back unchanged");
            show(cards, "Sales"); button(sales, "Serve Customers").doClick(0);
            check(visible(cards) == editor && business.getMasterOrderList().getOrders().size() == 601 + i,
                    "Resume the open editor without duplicating its order");
            button(editor, i == 0 ? "X Cancel" : "Submit").doClick(0);
            check(order.getStatus().equals(i == 0 ? "Cancelled" : "Submitted") && visible(cards) == sales,
                    "Existing explicit Cancel/Submit action retained");
        }
    }

    private static String snapshot(Business business) {
        StringBuilder result = new StringBuilder();
        result.append(business.getMasterOrderList().getOrders().size()).append(':').append(business.getSalesVolume());
        for (Supplier supplier : business.getSupplierDirectory().getSuplierList()) {
            result.append('|').append(supplier.getName());
            for (Product product : supplier.getProductCatalog().getProductList()) {
                result.append('|').append(product).append(':').append(product.getFloorPrice()).append(':')
                        .append(product.getTargetPrice()).append(':').append(product.getCeilingPrice()).append(':').append(product.getSalesVolume());
            }
        }
        for (CustomerProfile customer : business.getCustomerDirectory().getCustomerList()) {
            result.append('|').append(customer.getCustomerId());
            for (Order order : customer.getOrders()) {
                result.append('|').append(order.getStatus()).append(':').append(order.getOrderTotal());
                for (OrderItem item : order.getOrderItems()) {
                    result.append('|').append(item.getSelectedProduct()).append(':').append(item.getActualPrice()).append(':').append(item.getQuantity());
                }
            }
        }
        return result.toString();
    }

    private static void show(JPanel cards, String name) { ((CardLayout) cards.getLayout()).show(cards, name); }
    private static JPanel visible(JPanel cards) {
        for (Component c : cards.getComponents()) if (c.isVisible()) return (JPanel) c;
        throw new AssertionError("No visible card");
    }
    private static Component find(Container root, String name) {
        for (Component c : root.getComponents()) {
            if (name.equals(c.getName())) return c;
            if (c instanceof Container) { Component result = find((Container) c, name); if (result != null) return result; }
        }
        return null;
    }
    private static JButton button(Container root, String text) {
        for (Component c : root.getComponents()) {
            if (c instanceof JButton && text.equals(((JButton) c).getText())) return (JButton) c;
            if (c instanceof Container) { JButton result = button((Container) c, text); if (result != null) return result; }
        }
        return null;
    }
    private static JTextField textField(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JTextField) return (JTextField) c;
            if (c instanceof Container) { JTextField result = textField((Container) c); if (result != null) return result; }
        }
        return null;
    }
    private static JTable table(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JTable) return (JTable) c;
            if (c instanceof Container) { JTable result = table((Container) c); if (result != null) return result; }
        }
        return null;
    }
    private static void render(JPanel panel, String[] args, String name) {
        if (args.length == 0) return;
        try {
            prepareHeaders(panel);
            panel.setSize(880, 600); layout(panel);
            if (panel instanceof ReportViewJPanel) {
                JButton back = button(panel, "<< Back");
                for (int width : new int[] {730, 880}) {
                    panel.setSize(width, 510); layout(panel);
                    java.awt.Point point = SwingUtilities.convertPoint(back.getParent(), back.getLocation(), panel);
                    check(back.isVisible() && back.getWidth() >= back.getPreferredSize().width
                            && point.x >= 0 && point.x + back.getWidth() <= width,
                            "Contextual Back is visible and unclipped at desktop sizes");
                }
                panel.setSize(880, 600); layout(panel);
            }
            BufferedImage image = new BufferedImage(880, 600, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics(); panel.printAll(graphics); graphics.dispose();
            File directory = new File(args[0]); directory.mkdirs(); ImageIO.write(image, "png", new File(directory, name + ".png"));
        } catch (Exception ex) { throw new AssertionError(ex); }
    }
    private static void prepareHeaders(Container root) {
        for (Component component : root.getComponents()) {
            if (component instanceof JTable) {
                JTable table = (JTable) component;
                JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, table);
                // Reproduce normal JTable realization for offscreen evidence only.
                scroll.setColumnHeaderView(table.getTableHeader());
            } else if (component instanceof Container) {
                prepareHeaders((Container) component);
            }
        }
    }
    private static void layout(Container root) {
        root.doLayout(); for (Component c : root.getComponents()) if (c instanceof Container) layout((Container) c);
    }
    private static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
}
