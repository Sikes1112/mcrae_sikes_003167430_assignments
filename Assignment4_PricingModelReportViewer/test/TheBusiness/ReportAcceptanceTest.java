package TheBusiness;

import TheBusiness.Business.Business;
import TheBusiness.CustomerManagement.CustomerProfile;
import TheBusiness.CustomerManagement.CustomerSummary;
import TheBusiness.CustomerManagement.CustomersReport;
import TheBusiness.OrderManagement.Order;
import TheBusiness.OrderManagement.OrderItem;
import TheBusiness.ProductManagement.Product;
import TheBusiness.ProductManagement.ProductSummary;
import TheBusiness.ProductManagement.ProductsReport;
import TheBusiness.Supplier.Supplier;
import java.util.ArrayList;

/** Hand-calculated report fixtures, run directly without a test framework. */
public class ReportAcceptanceTest {

    public static void main(String[] args) {
        verifyProductFixture();
        verifyNumericPrices();
        verifyCustomerFixture();
        verifyCustomerEdgeCases();
        check(new ProductsReport(new Business("Empty")).getProductSummaries().isEmpty(), "Empty report");
        System.out.println("PASS: product regressions and customer totals, stable ties, status exclusions, refresh and edge cases");
    }

    private static void verifyProductFixture() {
        Business business = new Business("Product fixture");
        Supplier alpha = business.getSupplierDirectory().newSupplier("Alpha");
        Supplier beta = business.getSupplierDirectory().newSupplier("Beta");
        Supplier idle = business.getSupplierDirectory().newSupplier("Idle");
        Supplier free = business.getSupplierDirectory().newSupplier("FreeOnly");
        business.getSupplierDirectory().newSupplier("Empty catalog");
        Product a1 = alpha.getProductCatalog().newProduct("A1", 0, 1000, 100);
        Product a2 = alpha.getProductCatalog().newProduct("A2", 0, 1000, 400);
        Product b = beta.getProductCatalog().newProduct("B", 0, 1000, 250);
        idle.getProductCatalog().newProduct("I", 0, 1000, 400);
        free.getProductCatalog().newProduct("F", 0, 0, 0);
        CustomerProfile customer = business.getCustomerDirectory().newCustomerProfile(
                business.getPersonDirectory().newPerson("C1"));
        Order first = business.getMasterOrderList().newOrder(customer);
        OrderItem firstLine = first.newOrderItem(a1, 20, 2);
        first.Submit();
        Order second = business.getMasterOrderList().newOrder(customer);
        second.newOrderItem(a2, 40, 2);
        second.newOrderItem(b, 100, 2);
        second.newOrderItem(b, 300, 1);
        second.Submit();

        String[] productNames = {"A2", "I", "B", "A1", "F"};
        String[] supplierNames = {"Alpha", "Idle", "Beta", "Alpha", "FreeOnly"};
        int[] prices = {400, 400, 250, 100, 0};
        for (int repeat = 0; repeat < 2; repeat++) {
            ArrayList<ProductSummary> rows = new ProductsReport(business).getProductSummaries();
            check(rows.size() == 5, "All five actual products, no empty-supplier row");
            for (int i = 0; i < prices.length; i++) {
                ProductSummary row = rows.get(i);
                check(productNames[i].equals(row.getProductName()), "Fixture product at row " + i);
                check(supplierNames[i].equals(row.getSupplierName()), "Fixture supplier at row " + i);
                check(prices[i] == row.getProductPrice(), "Fixture target price at row " + i);
            }
        }
        check(a1.getTargetPrice() == 100 && a2.getTargetPrice() == 400 && b.getTargetPrice() == 250,
                "Catalog targets unchanged");
        check(firstLine.getSelectedProduct() == a1 && firstLine.getActualPrice() == 20
                && firstLine.getQuantity() == 2, "Original sale unchanged");
        check(first.getOrderTotal() == 40 && second.getOrderTotal() == 580
                && business.getSalesVolume() == 620, "Known order totals unchanged");
        check("Submitted".equals(first.getStatus()) && "Submitted".equals(second.getStatus())
                && customer.getOrders().size() == 2 && business.getMasterOrderList().getOrders().size() == 2,
                "Order registration/status unchanged");
        check(alpha.getProductCatalog().getProductList().get(0) == a1
                && alpha.getProductCatalog().getProductList().get(1) == a2, "Catalog order unchanged");

        // Keep the existing performance summaries and factory usable, with their original meaning.
        ProductSummary legacy = new ProductSummary(b);
        ProductSummary contextual = new ProductSummary(b, beta);
        check(legacy.getSalesRevenues() == 500 && legacy.getNumberAboveTarget() == 1
                && legacy.getNumberBelowTarget() == 1 && legacy.getProductPricePerformance() == -250,
                "Legacy actual-sales/performance calculations");
        check(contextual.getSalesRevenues() == 500 && contextual.getProductPricePerformance() == -250,
                "Supplier constructor preserves performance calculations");
        check(legacy.getSupplierName().equals("") && legacy.getProductPrice() == 250,
                "Legacy constructor remains usable without supplier context");
        ProductsReport performance = alpha.getProductCatalog().generatProductPerformanceReport();
        check(performance.getProductSummaries().get(0).getProductName().equals("A1"),
                "Legacy catalog factory retains catalog order");
        check(performance.getTopProductAboveTarget().getProductName().equals("A1"), "Legacy top tie");
        ProductsReport combined = new ProductsReport();
        combined.addProductSummary(new ProductSummary(a1));
        combined.addProductSummary(legacy);
        check(combined.getTopProductAboveTarget() == legacy, "Legacy top uses above-target sale count");
        System.out.println("Fixture: (A2,Alpha,400), (I,Idle,400), (B,Beta,250), (A1,Alpha,100), (F,FreeOnly,0)");
    }

    private static void verifyNumericPrices() {
        Business business = new Business("Numeric prices");
        Supplier supplier = business.getSupplierDirectory().newSupplier("Numbers");
        supplier.getProductCatalog().newProduct("Nine", 0, 1000, 9);
        supplier.getProductCatalog().newProduct("Hundred", 0, 1000, 100);
        ArrayList<ProductSummary> rows = new ProductsReport(business).getProductSummaries();
        check(rows.get(0).getProductName().equals("Hundred") && rows.get(1).getProductName().equals("Nine"),
                "Prices must sort numerically, not as strings");
    }

    private static void verifyCustomerFixture() {
        Business business = new Business("Customer fixture");
        Supplier alpha = business.getSupplierDirectory().newSupplier("Alpha");
        Supplier beta = business.getSupplierDirectory().newSupplier("Beta");
        Supplier free = business.getSupplierDirectory().newSupplier("FreeOnly");
        Product a1 = alpha.getProductCatalog().newProduct("A1", 0, 1000, 100);
        Product a2 = alpha.getProductCatalog().newProduct("A2", 0, 1000, 400);
        Product b = beta.getProductCatalog().newProduct("B", 0, 1000, 250);
        Product f = free.getProductCatalog().newProduct("F", 0, 0, 0);
        ArrayList<CustomerProfile> customers = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            customers.add(business.getCustomerDirectory().newCustomerProfile(
                    business.getPersonDirectory().newPerson("C" + i)));
        }
        Order first = addSubmittedSale(business, customers.get(0), a1, 20, 2); // 40
        Order second = business.getMasterOrderList().newOrder(customers.get(0));
        second.newOrderItem(a2, 40, 2); // 80
        second.newOrderItem(b, 100, 2); // 200
        second.Submit();
        Order c2 = business.getMasterOrderList().newOrder(customers.get(1));
        c2.newOrderItem(a1, 50, 2); // 100
        c2.newOrderItem(b, 10, 1); // 10
        c2.Submit();
        addSubmittedSale(business, customers.get(2), a1, 20, 4); // 80
        addSubmittedSale(business, customers.get(3), a2, 30, 2); // 60
        addSubmittedSale(business, customers.get(4), a1, 40, 1); // 40
        Order c6 = business.getMasterOrderList().newOrder(customers.get(5));
        c6.newOrderItem(a2, 10, 2); // 20
        c6.newOrderItem(b, 10, 2); // 20
        c6.Submit();
        addSubmittedSale(business, customers.get(6), b, 15, 2); // 30
        Order c8 = business.getMasterOrderList().newOrder(customers.get(7));
        c8.newOrderItem(a1, 0, 1);
        c8.newOrderItem(f, 0, 1);
        c8.Submit();
        Order canceled = business.getMasterOrderList().newOrder(customers.get(0));
        canceled.newOrderItem(a1, 999, 1);
        canceled.CancelOrder();
        Order draft = business.getMasterOrderList().newOrder(customers.get(1));
        draft.newOrderItem(b, 777, 1);

        String[] names = {"C1", "C2", "C3", "C4", "C5", "C6", "C7", "C8"};
        int[] totals = {320, 110, 80, 60, 40, 40, 30, 0};
        CustomersReport snapshot = business.getCustomerDirectory().generatCustomerPerformanceReport();
        for (int repeat = 0; repeat < 2; repeat++) {
            ArrayList<CustomerSummary> rows = business.getCustomerDirectory()
                    .generatCustomerPerformanceReport().getCustomerSummaries();
            check(rows.size() == 8, "All eight fixture customers");
            int sum = 0;
            for (int i = 0; i < totals.length; i++) {
                check(rows.get(i).getCustomerName().equals(names[i]) && rows.get(i).getTotalSales() == totals[i],
                        "Known customer ranking/total at row " + i);
                check(customers.get(i).getTotalSales() == totals[i], "Known profile total at row " + i);
                check(business.getCustomerDirectory().getCustomerList().get(i) == customers.get(i),
                        "Report must not reorder the customer directory");
                sum += rows.get(i).getTotalSales();
            }
            check(sum == 680, "Independent submitted fixture sales reconciliation");
        }
        check(first.getOrderTotal() == 40 && second.getOrderTotal() == 280 && c2.getOrderTotal() == 110,
                "Original submitted order totals unchanged");
        check(canceled.getOrderTotal() == 999 && draft.getOrderTotal() == 777
                && canceled.getStatus().equals("Cancelled") && draft.getStatus().equals("in process"),
                "Excluded orders retain their actual totals and original statuses");
        check(first.getStatus().equals("Submitted") && first.getCustomer() == customers.get(0)
                && first.getOrderItems().get(0).getSelectedProduct() == a1
                && first.getOrderItems().get(0).getActualPrice() == 20
                && first.getOrderItems().get(0).getQuantity() == 2, "Original sale state unchanged");
        check(a1.getTargetPrice() == 100 && a2.getTargetPrice() == 400 && b.getTargetPrice() == 250
                && a1.getFloorPrice() == 0 && a1.getCeilingPrice() == 1000, "Catalog prices unchanged");
        check(business.getSalesVolume() == 2456 && business.getMasterOrderList().getOrders().size() == 11
                && customers.get(0).getOrders().size() == 3 && customers.get(1).getOrders().size() == 2,
                "Unfiltered history and order registration unchanged");

        // A reconstructed report sees new sales without repopulating the Business.
        addSubmittedSale(business, customers.get(7), a1, 5, 2);
        ArrayList<CustomerSummary> refreshed = business.getCustomerDirectory()
                .generatCustomerPerformanceReport().getCustomerSummaries();
        check(refreshed.get(7).getCustomerName().equals("C8") && refreshed.get(7).getTotalSales() == 10,
                "Fresh report reflects the added sale");
        check(snapshot.getCustomerSummaries().get(7).getTotalSales() == 0, "Old total snapshot remains unchanged");
        System.out.println("Customer fixture: C1=320, C2=110, C3=80, C4=60, C5=40, C6=40, C7=30, C8=0; sum=680");
    }

    private static Order addSubmittedSale(Business business, CustomerProfile customer, Product product,
            int actualPrice, int quantity) {
        Order order = business.getMasterOrderList().newOrder(customer);
        order.newOrderItem(product, actualPrice, quantity);
        order.Submit();
        return order;
    }

    private static void verifyCustomerEdgeCases() {
        Business business = new Business("Customer edge cases");
        check(business.getCustomerDirectory().generatCustomerPerformanceReport()
                .getCustomerSummaries().isEmpty(), "Empty customer directory");
        CustomerProfile zero = business.getCustomerDirectory().newCustomerProfile(
                business.getPersonDirectory().newPerson("No eligible sales"));
        check(zero.getTotalSales() == 0 && business.getCustomerDirectory().generatCustomerPerformanceReport()
                .getCustomerSummaries().get(0).getTotalSales() == 0, "Customer without orders");
        Product product = business.getSupplierDirectory().newSupplier("Edge supplier")
                .getProductCatalog().newProduct("Edge product", 0, 1000, 500);
        Order draft = business.getMasterOrderList().newOrder(zero);
        draft.newOrderItem(product, 100, 1);
        Order canceled = business.getMasterOrderList().newOrder(zero);
        canceled.newOrderItem(product, 200, 1);
        canceled.CancelOrder();
        Order nullStatus = business.getMasterOrderList().newOrder(zero,
                business.getSalesPersonDirectory().newSalesPersonProfile(
                        business.getPersonDirectory().newPerson("Fixture salesperson")));
        nullStatus.newOrderItem(product, 300, 1);
        check(nullStatus.getStatus() == null && zero.getTotalSales() == 0,
                "Existing null-status, draft and canceled orders are excluded");
        CustomerProfile same1 = business.getCustomerDirectory().newCustomerProfile(
                business.getPersonDirectory().newPerson("Same Name"));
        CustomerProfile same2 = business.getCustomerDirectory().newCustomerProfile(
                business.getPersonDirectory().newPerson("Same Name"));
        addSubmittedSale(business, same1, product, 10, 1);
        addSubmittedSale(business, same2, product, 20, 1);
        ArrayList<CustomerSummary> rows = business.getCustomerDirectory()
                .generatCustomerPerformanceReport().getCustomerSummaries();
        check(rows.size() == 3 && rows.get(0).getCustomerName().equals("Same Name")
                && rows.get(0).getTotalSales() == 20 && rows.get(1).getCustomerName().equals("Same Name")
                && rows.get(1).getTotalSales() == 10 && rows.get(2).getTotalSales() == 0,
                "Same-name distinct customers remain separate; zero-sales customer retained last");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
