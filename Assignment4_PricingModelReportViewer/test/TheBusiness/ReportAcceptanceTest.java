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
import TheBusiness.Supplier.SupplierReport;
import TheBusiness.Supplier.SupplierSummary;
import java.util.ArrayList;

/** Hand-calculated report fixtures, run directly without a test framework. */
public class ReportAcceptanceTest {

    public static void main(String[] args) {
        verifyProductFixture();
        verifyNumericPrices();
        verifyCustomerFixture();
        verifyCustomerEdgeCases();
        verifySupplierFixture();
        verifySupplierEdgeCases();
        check(new ProductsReport(new Business("Empty")).getProductSummaries().isEmpty(), "Empty report");
        System.out.println("PASS: product/customer regressions and supplier mathematics, attribution, eligibility, ties and zero cases");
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

        SupplierReport supplierSnapshot = new SupplierReport(business);
        ArrayList<SupplierSummary> supplierRows = supplierSnapshot.getSupplierSummaries();
        verifySupplier(supplierRows.get(0), "Alpha", 420, 7, 7.0 / 8, 60, 20.0 / 21);
        verifySupplier(supplierRows.get(1), "Beta", 260, 4, 0.5, 65, 1);
        verifySupplier(supplierRows.get(2), "FreeOnly", 0, 1, 1.0 / 8, 0, 0);
        check(supplierRows.get(0).getTotalSales() + supplierRows.get(1).getTotalSales() == 680,
                "Planned fixture supplier/customer submitted sales reconcile");

        // A reconstructed report sees new sales without repopulating the Business.
        addSubmittedSale(business, customers.get(7), a1, 5, 2);
        ArrayList<CustomerSummary> refreshed = business.getCustomerDirectory()
                .generatCustomerPerformanceReport().getCustomerSummaries();
        check(refreshed.get(7).getCustomerName().equals("C8") && refreshed.get(7).getTotalSales() == 10,
                "Fresh report reflects the added sale");
        check(snapshot.getCustomerSummaries().get(7).getTotalSales() == 0, "Old total snapshot remains unchanged");
        verifySupplier(new SupplierReport(business).getSupplierSummaries().get(0),
                "Alpha", 430, 7, 7.0 / 8, 430.0 / 7, 40.0 / 43);
        check(supplierSnapshot.getSupplierSummaries().get(0).getTotalSales() == 420,
                "Old supplier snapshot unchanged after deliberate new sale");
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
        verifySupplier(new SupplierReport(business).getSupplierSummaries().get(0),
                "Edge supplier", 30, 2, 2.0 / 3, 15, 1);
    }

    private static void verifySupplierFixture() {
        Business business = new Business("Supplier fixture");
        Supplier alpha = business.getSupplierDirectory().newSupplier("Alpha");
        Supplier beta = business.getSupplierDirectory().newSupplier("Beta");
        Supplier gamma = business.getSupplierDirectory().newSupplier("Gamma");
        Product a = alpha.getProductCatalog().newProduct("Alpha product", 0, 1000, 500);
        Product b = beta.getProductCatalog().newProduct("Beta product", 0, 1000, 400);
        Product g = gamma.getProductCatalog().newProduct("Gamma product", 0, 1000, 300);
        ArrayList<CustomerProfile> customers = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            customers.add(business.getCustomerDirectory().newCustomerProfile(
                    business.getPersonDirectory().newPerson("C" + i)));
        }
        Order first = addSubmittedSale(business, customers.get(0), a, 50, 2); // Alpha 100
        Order mixed = business.getMasterOrderList().newOrder(customers.get(0));
        mixed.newOrderItem(a, 10, 3); // Alpha 30
        mixed.newOrderItem(a, 35, 2); // Alpha 70, so C1 Alpha total = 200
        mixed.newOrderItem(b, 20, 2); // Beta 40
        mixed.Submit();
        Order c2 = business.getMasterOrderList().newOrder(customers.get(1));
        c2.newOrderItem(a, 25, 4); // Alpha 100
        c2.newOrderItem(b, 30, 2); // Beta 60
        c2.Submit();
        addSubmittedSale(business, customers.get(2), a, 10, 5); // 50
        addSubmittedSale(business, customers.get(3), a, 20, 2); // 40
        addSubmittedSale(business, customers.get(4), a, 10, 3); // 30
        addSubmittedSale(business, customers.get(5), a, 10, 2); // 20
        Order canceled = business.getMasterOrderList().newOrder(customers.get(6));
        canceled.newOrderItem(g, 900, 1);
        canceled.CancelOrder();
        Order draft = business.getMasterOrderList().newOrder(customers.get(7));
        draft.newOrderItem(a, 800, 1);
        Order canceledBeta = business.getMasterOrderList().newOrder(customers.get(7));
        canceledBeta.newOrderItem(b, 700, 1);
        canceledBeta.CancelOrder();
        for (int repeat = 0; repeat < 2; repeat++) {
            ArrayList<SupplierSummary> rows = new SupplierReport(business).getSupplierSummaries();
            check(rows.size() == 3, "Every supplier appears, including Gamma");
            verifySupplier(rows.get(0), "Alpha", 440, 6, 0.75, 440.0 / 6, 420.0 / 440);
            verifySupplier(rows.get(1), "Beta", 100, 2, 0.25, 50, 1);
            verifySupplier(rows.get(2), "Gamma", 0, 0, 0, 0, 0);
            int customerSales = 0;
            for (CustomerSummary customer : business.getCustomerDirectory()
                    .generatCustomerPerformanceReport().getCustomerSummaries()) {
                customerSales += customer.getTotalSales();
            }
            check(rows.get(0).getTotalSales() + rows.get(1).getTotalSales() == 540
                    && customerSales == 540, "Hand-calculated supplier/customer reconciliation");
        }
        check(business.getSupplierDirectory().getSuplierList().get(0) == alpha
                && business.getSupplierDirectory().getSuplierList().get(1) == beta
                && business.getSupplierDirectory().getSuplierList().get(2) == gamma, "Supplier order unchanged");
        check(first.getOrderTotal() == 100 && mixed.getOrderTotal() == 140 && c2.getOrderTotal() == 160
                && first.getStatus().equals("Submitted") && mixed.getStatus().equals("Submitted"),
                "Original submitted totals and statuses unchanged");
        check(mixed.getOrderItems().get(0).getSelectedProduct() == a
                && mixed.getOrderItems().get(0).getActualPrice() == 10
                && mixed.getOrderItems().get(0).getQuantity() == 3 && a.getTargetPrice() == 500,
                "Product reference, actual price, quantity and catalog target unchanged");
        check(canceled.getStatus().equals("Cancelled") && draft.getStatus().equals("in process")
                && canceledBeta.getStatus().equals("Cancelled") && business.getSalesVolume() == 2940,
                "Ineligible histories unchanged and excluded from supplier report");
        System.out.println("Supplier fixture: Alpha S=440 D=6 loyalty=.75 average=440/6 top5=420/440; "
                + "Beta S=100 D=2 loyalty=.25 average=50 top5=1; Gamma all zero");
    }

    private static void verifySupplierEdgeCases() {
        Business zero = new Business("Zero cases");
        check(new SupplierReport(zero).getSupplierSummaries().isEmpty(), "Empty supplier directory");
        Supplier free = zero.getSupplierDirectory().newSupplier("Free");
        verifySupplier(new SupplierReport(zero).getSupplierSummaries().get(0), "Free", 0, 0, 0, 0, 0);
        Product freeProduct = free.getProductCatalog().newProduct("Free product", 0, 0, 0);
        CustomerProfile buyer = zero.getCustomerDirectory().newCustomerProfile(
                zero.getPersonDirectory().newPerson("Buyer"));
        zero.getCustomerDirectory().newCustomerProfile(zero.getPersonDirectory().newPerson("No orders"));
        addSubmittedSale(zero, buyer, freeProduct, 0, 2);
        addSubmittedSale(zero, buyer, freeProduct, 0, 1);
        verifySupplier(new SupplierReport(zero).getSupplierSummaries().get(0), "Free", 0, 1, 0.5, 0, 0);

        Business cutoff = new Business("Top five cutoff tie");
        Product product = cutoff.getSupplierDirectory().newSupplier("Cutoff")
                .getProductCatalog().newProduct("Cutoff product", 0, 1000, 500);
        // Unsorted input: top five are 100+90+80+70+60=400, retaining just one tied 60.
        int[] sales = {60, 100, 60, 90, 80, 70};
        for (int i = 0; i < sales.length; i++) {
            CustomerProfile customer = cutoff.getCustomerDirectory().newCustomerProfile(
                    cutoff.getPersonDirectory().newPerson("Customer " + i));
            addSubmittedSale(cutoff, customer, product, sales[i], 1);
        }
        verifySupplier(new SupplierReport(cutoff).getSupplierSummaries().get(0),
                "Cutoff", 460, 6, 1, 230.0 / 3, 20.0 / 23);

        Business names = new Business("Same-name identities");
        Supplier one = names.getSupplierDirectory().newSupplier("Same supplier");
        Supplier two = names.getSupplierDirectory().newSupplier("Same supplier");
        Product p1 = one.getProductCatalog().newProduct("Same product", 0, 1000, 500);
        Product p2 = two.getProductCatalog().newProduct("Same product", 0, 1000, 500);
        CustomerProfile c1 = names.getCustomerDirectory().newCustomerProfile(
                names.getPersonDirectory().newPerson("Same customer"));
        CustomerProfile c2 = names.getCustomerDirectory().newCustomerProfile(
                names.getPersonDirectory().newPerson("Same customer"));
        Order mixed1 = names.getMasterOrderList().newOrder(c1);
        mixed1.newOrderItem(p1, 10, 1);
        mixed1.newOrderItem(p2, 20, 2);
        mixed1.Submit();
        Order mixed2 = names.getMasterOrderList().newOrder(c2);
        mixed2.newOrderItem(p1, 10, 2);
        mixed2.newOrderItem(p2, 15, 2);
        mixed2.Submit();
        ArrayList<SupplierSummary> rows = new SupplierReport(names).getSupplierSummaries();
        check(rows.size() == 2, "Same-name suppliers retained separately");
        verifySupplier(rows.get(0), "Same supplier", 30, 2, 1, 15, 1);
        verifySupplier(rows.get(1), "Same supplier", 70, 2, 1, 35, 1);
    }

    private static void verifySupplier(SupplierSummary row, String name, int sales, int purchasers,
            double loyalty, double average, double top5) {
        check(row.getSupplierName().equals(name) && row.getTotalSales() == sales
                && row.getPurchasingCustomerCount() == purchasers, "Supplier identity/sales/purchaser count: " + name);
        check(Math.abs(row.getLoyaltyScore() - loyalty) <= 1e-9, "Loyalty: " + name);
        check(Math.abs(row.getAverageSpendingPerCustomer() - average) <= 1e-9, "Average spending: " + name);
        check(Math.abs(row.getTop5SalesScore() - top5) <= 1e-9, "Top-five score: " + name);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
