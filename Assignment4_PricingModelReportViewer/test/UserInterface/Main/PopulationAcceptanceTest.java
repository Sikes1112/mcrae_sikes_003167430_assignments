package UserInterface.Main;

import TheBusiness.Business.Business;
import TheBusiness.CustomerManagement.CustomerProfile;
import TheBusiness.CustomerManagement.CustomerSummary;
import TheBusiness.OrderManagement.Order;
import TheBusiness.OrderManagement.OrderItem;
import TheBusiness.ProductManagement.Product;
import TheBusiness.ProductManagement.ProductSummary;
import TheBusiness.ProductManagement.ProductsReport;
import TheBusiness.Supplier.Supplier;
import TheBusiness.Supplier.SupplierReport;
import TheBusiness.Supplier.SupplierSummary;
import java.util.ArrayList;
import UserInterface.Reports.ReportViewerAcceptanceTest;

/** Focused, main-based checks; no testing framework or GUI is required. */
public class PopulationAcceptanceTest {

    public static void main(String[] args) throws Exception {
        Business first = ConfigureABusiness.initialize();
        verifyPopulation(first);
        verifySamples(first);
        String original = describe(first);
        verifyProductReport(first);
        verifyCustomerReport(first);
        verifySupplierReport(first);
        ReportViewerAcceptanceTest.verifyPopulatedBusiness(first);
        check(original.equals(describe(first)), "Report generation must not mutate the business");
        Business second = ConfigureABusiness.initialize();
        verifyPopulation(second);
        check(original.equals(describe(second)), "Fresh initialization must be reproducible");
        check(original.equals(describe(first)), "Reinitialization must leave the first business intact");
        verifySeparateGraphs(first, second);
        verifyRejectedItems();
        System.out.println("PASS: counts, references, pricing, sample totals, determinism and rejection checks");
    }

    private static void verifyPopulation(Business business) {
        ArrayList<Supplier> suppliers = business.getSupplierDirectory().getSuplierList();
        ArrayList<CustomerProfile> customers = business.getCustomerDirectory().getCustomerList();
        ArrayList<Product> products = new ArrayList<>();
        ArrayList<String> names = new ArrayList<>();
        ArrayList<Supplier> seenSuppliers = new ArrayList<>();
        int populatedCatalogs = 0;
        for (int s = 0; s < suppliers.size(); s++) {
            Supplier supplier = suppliers.get(s);
            check(!seenSuppliers.contains(supplier), "Duplicate supplier reference");
            seenSuppliers.add(supplier);
            check(!names.contains(supplier.getName()), "Duplicate supplier name");
            names.add(supplier.getName());
            int count = supplier.getProductCatalog().getProductList().size();
            check(count == (s < 30 ? 50 : 0), "Incorrect catalog size");
            if (count > 0) {
                populatedCatalogs++;
            }
            for (Product product : supplier.getProductCatalog().getProductList()) {
                check(!products.contains(product), "Product reused across catalogs");
                check(!names.contains(product.toString()), "Duplicate product name");
                names.add(product.toString());
                products.add(product);
                check(product.getFloorPrice() >= 0
                        && product.getFloorPrice() <= product.getTargetPrice()
                        && product.getTargetPrice() <= product.getCeilingPrice(), "Invalid price range");
            }
        }
        check(suppliers.size() == 50 && populatedCatalogs == 30 && products.size() == 1500,
                "Supplier/product counts");
        check(customers.size() == 300, "Customer count");
        ArrayList<CustomerProfile> seenCustomers = new ArrayList<>();
        ArrayList<Order> seenOrders = new ArrayList<>();
        ArrayList<OrderItem> seenItems = new ArrayList<>();
        long[] productSales = new long[products.size()];
        long totalSales = 0;
        int minimumQuantity = Integer.MAX_VALUE;
        int maximumQuantity = 0;
        int minimumTarget = Integer.MAX_VALUE;
        int maximumTarget = 0;
        long minimumSpending = Long.MAX_VALUE;
        long maximumSpending = 0;
        boolean below = false;
        boolean at = false;
        boolean above = false;
        for (CustomerProfile customer : customers) {
            check(!seenCustomers.contains(customer), "Duplicate customer reference");
            seenCustomers.add(customer);
            check(!names.contains(customer.toString()), "Duplicate customer name");
            names.add(customer.toString());
            check(business.getPersonDirectory().findPerson(customer.getCustomerId()) == customer.getPerson(),
                    "Customer must reference its registered Person");
            check(customer.getOrders().size() >= 1 && customer.getOrders().size() <= 3,
                    "Customer must own 1-3 orders");
            long customerSales = 0;
            for (Order order : customer.getOrders()) {
                check(order.getCustomer() == customer, "Wrong customer on order");
                check(!seenOrders.contains(order), "Order reused/registered twice");
                seenOrders.add(order);
                check(business.getMasterOrderList().getOrders().contains(order), "Missing master order");
                check("Submitted".equals(order.getStatus()), "Order must be submitted");
                check(order.getOrderItems().size() >= 1 && order.getOrderItems().size() <= 10,
                        "Order must contain 1-10 lines");
                long orderSales = 0;
                for (OrderItem item : order.getOrderItems()) {
                    check(!seenItems.contains(item), "Order item reused across orders");
                    seenItems.add(item);
                    Product product = item.getSelectedProduct();
                    int productIndex = products.indexOf(product);
                    check(productIndex >= 0, "Order item must reference a catalog-owned product");
                    check(item.getQuantity() >= 1 && item.getQuantity() <= 5, "Invalid quantity");
                    check(item.getActualPrice() >= product.getFloorPrice()
                            && item.getActualPrice() <= product.getCeilingPrice(), "Selling price outside bounds");
                    // Calculate from stored unit price and quantity, independently of model total methods.
                    long expected = (long) item.getActualPrice() * item.getQuantity();
                    check(item.getOrderItemTotal() == expected, "Incorrect line total");
                    orderSales += expected;
                    productSales[productIndex] += expected;
                    minimumQuantity = Math.min(minimumQuantity, item.getQuantity());
                    maximumQuantity = Math.max(maximumQuantity, item.getQuantity());
                    minimumTarget = Math.min(minimumTarget, product.getTargetPrice());
                    maximumTarget = Math.max(maximumTarget, product.getTargetPrice());
                    below |= item.getActualPrice() < product.getTargetPrice();
                    at |= item.getActualPrice() == product.getTargetPrice();
                    above |= item.getActualPrice() > product.getTargetPrice();
                }
                check(orderSales == order.getOrderTotal(), "Incorrect order total");
                customerSales += orderSales;
            }
            totalSales += customerSales;
            minimumSpending = Math.min(minimumSpending, customerSales);
            maximumSpending = Math.max(maximumSpending, customerSales);
        }
        check(seenOrders.size() == 600 && seenItems.size() == 3300, "Order/line counts");
        check(business.getMasterOrderList().getOrders().size() == seenOrders.size(), "Master count mismatch");
        ArrayList<Order> masterSeen = new ArrayList<>();
        for (Order order : business.getMasterOrderList().getOrders()) {
            check(seenOrders.contains(order) && !masterSeen.contains(order), "Orphan/duplicate master order");
            masterSeen.add(order);
        }
        for (int p = 0; p < products.size(); p++) {
            check(productSales[p] == products.get(p).getSalesVolume(), "Product history registration mismatch");
        }
        for (int s = 0; s < 30; s++) {
            long supplierSales = 0;
            for (Product product : suppliers.get(s).getProductCatalog().getProductList()) {
                supplierSales += productSales[products.indexOf(product)];
            }
            check(supplierSales > 0, "Every product-bearing supplier needs sales");
        }
        check(minimumQuantity == 1 && maximumQuantity == 5 && minimumTarget < maximumTarget
                && minimumSpending < maximumSpending && below && at && above, "Insufficient sample variation");
        check(totalSales == business.getSalesVolume() && totalSales <= Integer.MAX_VALUE, "Business total mismatch");
        check(business.getUserAccountDirectory().AuthenticateUser("Sales", "XXXX") != null
                && business.getUserAccountDirectory().AuthenticateUser("Marketing", "XXXX") != null,
                "Existing login accounts must remain usable");
        System.out.println("Population: 1 Business, 50 suppliers, 30 x 50 products, 300 customers, "
                + seenOrders.size() + " submitted orders, " + seenItems.size() + " lines; sales=" + totalSales);
    }

    private static void verifyProductReport(Business business) {
        ArrayList<Product> catalogProducts = new ArrayList<>();
        ArrayList<Supplier> owners = new ArrayList<>();
        for (Supplier supplier : business.getSupplierDirectory().getSuplierList()) {
            for (Product product : supplier.getProductCatalog().getProductList()) {
                catalogProducts.add(product);
                owners.add(supplier);
            }
        }
        ArrayList<ProductSummary> rows = new ProductsReport(business).getProductSummaries();
        ArrayList<ProductSummary> repeated = new ProductsReport(business).getProductSummaries();
        check(rows.size() == 1500 && rows.size() == catalogProducts.size(), "All 1500 products required");
        check(rows.get(0).getProductPrice() == 488 && rows.get(1499).getProductPrice() == 100,
                "Independently known generated maximum/minimum target prices");
        ArrayList<Product> seen = new ArrayList<>();
        int previousPrice = Integer.MAX_VALUE;
        int previousCatalogIndex = -1;
        for (int r = 0; r < rows.size(); r++) {
            ProductSummary row = rows.get(r);
            int catalogIndex = -1;
            for (int p = 0; p < catalogProducts.size(); p++) {
                if (catalogProducts.get(p).toString().equals(row.getProductName())
                        && owners.get(p).getName().equals(row.getSupplierName())) {
                    catalogIndex = p;
                    break;
                }
            }
            check(catalogIndex >= 0, "Report row must match a real product and its owning supplier");
            Product product = catalogProducts.get(catalogIndex);
            check(!seen.contains(product), "Duplicate product in report");
            seen.add(product);
            check(row.getProductPrice() == product.getTargetPrice(), "Report must use target price");
            check(row.getProductPrice() <= previousPrice, "Descending numeric prices");
            if (row.getProductPrice() == previousPrice) {
                check(catalogIndex > previousCatalogIndex, "Ties retain supplier/catalog insertion order");
            }
            previousPrice = row.getProductPrice();
            previousCatalogIndex = catalogIndex;
            check(repeated.get(r).getProductName().equals(row.getProductName())
                    && repeated.get(r).getSupplierName().equals(row.getSupplierName())
                    && repeated.get(r).getProductPrice() == row.getProductPrice(), "Repeat report ordering");
        }
        check(seen.size() == catalogProducts.size(), "No catalog product omitted");
        System.out.println("Product report: 1500 unique catalog products; correct suppliers; descending 488..100; stable ties");
    }

    private static void verifyCustomerReport(Business business) {
        ArrayList<CustomerProfile> customers = business.getCustomerDirectory().getCustomerList();
        ArrayList<CustomerProfile> originalOrder = new ArrayList<>(customers);
        ArrayList<CustomerSummary> rows = business.getCustomerDirectory()
                .generatCustomerPerformanceReport().getCustomerSummaries();
        ArrayList<CustomerSummary> repeated = business.getCustomerDirectory()
                .generatCustomerPerformanceReport().getCustomerSummaries();
        check(rows.size() == 300, "All 300 customer rows required");
        ArrayList<CustomerProfile> seen = new ArrayList<>();
        long sum = 0;
        int previousTotal = Integer.MAX_VALUE;
        int previousIndex = -1;
        for (int r = 0; r < rows.size(); r++) {
            CustomerSummary row = rows.get(r);
            CustomerProfile customer = business.getCustomerDirectory().findCustomer(row.getCustomerName());
            check(customer != null && !seen.contains(customer), "Valid customer, exactly one row");
            seen.add(customer);
            long expected = 0;
            for (Order order : customer.getOrders()) {
                if ("Submitted".equals(order.getStatus())) {
                    for (OrderItem item : order.getOrderItems()) {
                        expected += (long) item.getActualPrice() * item.getQuantity();
                    }
                }
            }
            check(row.getTotalSales() == expected && row.getTotalSales() >= 0,
                    "Report total reconciles to actual unit prices and quantities");
            check(row.getTotalSales() <= previousTotal, "Descending customer sales");
            int index = originalOrder.indexOf(customer);
            if (row.getTotalSales() == previousTotal) {
                check(index > previousIndex, "Sales ties retain customer directory order");
            }
            previousTotal = row.getTotalSales();
            previousIndex = index;
            sum += row.getTotalSales();
            check(repeated.get(r).getCustomerName().equals(row.getCustomerName())
                    && repeated.get(r).getTotalSales() == row.getTotalSales(), "Reproducible customer report");
        }
        check(seen.size() == customers.size(), "No customer omitted");
        for (int i = 0; i < originalOrder.size(); i++) {
            check(customers.get(i) == originalOrder.get(i), "Customer directory order unchanged");
        }
        check(sum == 2916400, "Customer totals must reconcile to independently established population sales");
        System.out.println("Customer report: 300 unique customers; descending sales; stable ties; total=" + sum);
    }

    private static void verifySupplierReport(Business business) {
        ArrayList<Supplier> suppliers = business.getSupplierDirectory().getSuplierList();
        ArrayList<Supplier> originalOrder = new ArrayList<>(suppliers);
        long[] expectedSales = new long[suppliers.size()];
        int[] expectedPurchasers = new int[suppliers.size()];
        // Inspect each customer line once and locate its unique catalog owner.
        for (CustomerProfile customer : business.getCustomerDirectory().getCustomerList()) {
            long[] spending = new long[suppliers.size()];
            boolean[] purchased = new boolean[suppliers.size()];
            for (Order order : customer.getOrders()) {
                if ("Submitted".equals(order.getStatus())) {
                    for (OrderItem item : order.getOrderItems()) {
                        int owner = -1;
                        for (int s = 0; s < suppliers.size(); s++) {
                            if (suppliers.get(s).getProductCatalog().getProductList()
                                    .contains(item.getSelectedProduct())) {
                                check(owner == -1, "A product cannot belong to multiple supplier catalogs");
                                owner = s;
                            }
                        }
                        check(owner >= 0, "Each submitted line must have a supplier");
                        spending[owner] += (long) item.getActualPrice() * item.getQuantity();
                        purchased[owner] = true;
                    }
                }
            }
            for (int s = 0; s < suppliers.size(); s++) {
                expectedSales[s] += spending[s];
                if (purchased[s]) {
                    expectedPurchasers[s]++;
                }
            }
        }
        ArrayList<SupplierSummary> rows = new SupplierReport(business).getSupplierSummaries();
        ArrayList<SupplierSummary> repeated = new SupplierReport(business).getSupplierSummaries();
        check(rows.size() == 50 && repeated.size() == 50, "All 50 supplier rows required");
        long total = 0;
        for (int s = 0; s < suppliers.size(); s++) {
            SupplierSummary row = rows.get(s);
            check(suppliers.get(s) == originalOrder.get(s), "Supplier directory unchanged");
            check(row.getSupplierName().equals(originalOrder.get(s).getName()), "Supplier order/identity");
            check(row.getTotalSales() == expectedSales[s] && row.getTotalSales() >= 0
                    && row.getPurchasingCustomerCount() == expectedPurchasers[s], "Sales/purchaser attribution");
            double loyalty = expectedPurchasers[s] / 300.0;
            double average = expectedPurchasers[s] == 0 ? 0 : (double) expectedSales[s] / expectedPurchasers[s];
            check(Math.abs(row.getLoyaltyScore() - loyalty) <= 1e-9, "All 300 customers as loyalty denominator");
            check(Math.abs(row.getAverageSpendingPerCustomer() - average) <= 1e-9, "Purchaser average denominator");
            check(row.getLoyaltyScore() >= 0 && row.getLoyaltyScore() <= 1
                    && row.getTop5SalesScore() >= 0 && row.getTop5SalesScore() <= 1, "Finite valid score ratios");
            if (s >= 30) {
                check(row.getTotalSales() == 0 && row.getPurchasingCustomerCount() == 0
                        && row.getLoyaltyScore() == 0 && row.getAverageSpendingPerCustomer() == 0
                        && row.getTop5SalesScore() == 0, "All 20 empty suppliers retained with zero values");
            }
            SupplierSummary again = repeated.get(s);
            check(row.getSupplierName().equals(again.getSupplierName())
                    && row.getTotalSales() == again.getTotalSales()
                    && row.getPurchasingCustomerCount() == again.getPurchasingCustomerCount()
                    && row.getLoyaltyScore() == again.getLoyaltyScore()
                    && row.getAverageSpendingPerCustomer() == again.getAverageSpendingPerCustomer()
                    && row.getTop5SalesScore() == again.getTop5SalesScore(), "Deterministic supplier summaries");
            total += row.getTotalSales();
        }
        long customerTotal = 0;
        for (CustomerSummary row : business.getCustomerDirectory()
                .generatCustomerPerformanceReport().getCustomerSummaries()) {
            customerTotal += row.getTotalSales();
        }
        check(total == 2916400 && total == customerTotal && total == business.getSalesVolume(),
                "Supplier/customer/global actual sales reconciliation");
        System.out.println("Supplier report: 50 rows, 20 zero-sales suppliers; supplier/customer/global sales=" + total);
    }

    private static void verifySamples(Business business) {
        ArrayList<CustomerProfile> customers = business.getCustomerDirectory().getCustomerList();
        Order firstOrder = customers.get(0).getOrders().get(0);
        OrderItem firstItem = firstOrder.getOrderItems().get(0);
        check(firstItem.getSelectedProduct() == business.getSupplierDirectory().getSuplierList()
                .get(0).getProductCatalog().getProductList().get(0), "First product reference");
        check(firstItem.getSelectedProduct().getTargetPrice() == 100
                && firstItem.getActualPrice() == 90 && firstItem.getQuantity() == 1
                && firstItem.getOrderItemTotal() == 90 && firstOrder.getOrderTotal() == 90, "First known sale");
        // Customer 002: order 1 is 124*2 + 170*3 = 758.
        // Order 2 is 166*4 + 182*5 + 228*1 + 174*2 + 190*3 = 2720.
        check(customers.get(1).getOrders().get(0).getOrderTotal() == 758, "Known two-line order total");
        check(customers.get(1).getOrders().get(1).getOrderTotal() == 2720, "Known five-line order total");
        System.out.println("Independent sample order totals: 90, 758, 2720");
    }

    private static String describe(Business business) {
        StringBuilder result = new StringBuilder();
        for (Supplier supplier : business.getSupplierDirectory().getSuplierList()) {
            result.append(supplier.getName()).append('\n');
            for (Product product : supplier.getProductCatalog().getProductList()) {
                result.append(product).append(':').append(product.getFloorPrice()).append(':')
                        .append(product.getTargetPrice()).append(':').append(product.getCeilingPrice())
                        .append(':').append(product.getSalesVolume()).append('\n');
            }
        }
        for (CustomerProfile customer : business.getCustomerDirectory().getCustomerList()) {
            result.append(customer).append('\n');
            for (Order order : customer.getOrders()) {
                result.append(order.getStatus()).append(':').append(order.getOrderTotal()).append('\n');
                for (OrderItem item : order.getOrderItems()) {
                    result.append(item.getSelectedProduct()).append(':').append(item.getActualPrice())
                            .append(':').append(item.getQuantity()).append('\n');
                }
            }
        }
        return result.toString();
    }

    private static void verifySeparateGraphs(Business first, Business second) {
        check(first != second && first.getSupplierDirectory() != second.getSupplierDirectory()
                && first.getCustomerDirectory() != second.getCustomerDirectory()
                && first.getMasterOrderList() != second.getMasterOrderList(), "Shared business/directories");
        for (int s = 0; s < 50; s++) {
            Supplier a = first.getSupplierDirectory().getSuplierList().get(s);
            Supplier b = second.getSupplierDirectory().getSuplierList().get(s);
            check(a != b && a.getProductCatalog() != b.getProductCatalog(), "Shared supplier/catalog");
            for (Product product : a.getProductCatalog().getProductList()) {
                check(!b.getProductCatalog().getProductList().contains(product), "Shared product");
            }
        }
        for (CustomerProfile a : first.getCustomerDirectory().getCustomerList()) {
            check(!second.getCustomerDirectory().getCustomerList().contains(a), "Shared customer");
            check(second.getPersonDirectory().findPerson(a.getCustomerId()) != a.getPerson(), "Shared Person");
            for (Order order : a.getOrders()) {
                check(!second.getMasterOrderList().getOrders().contains(order), "Shared order");
            }
        }
        // Each item points only to its own graph's products (also checked by verifyPopulation).
    }

    private static void verifyRejectedItems() {
        Business fixture = new Business("Validation fixture");
        CustomerProfile customer = fixture.getCustomerDirectory().newCustomerProfile(
                fixture.getPersonDirectory().newPerson("Fixture customer"));
        Product product = fixture.getSupplierDirectory().newSupplier("Fixture supplier")
                .getProductCatalog().newProduct("Fixture product", 0, 100, 50);
        Order order = fixture.getMasterOrderList().newOrder(customer);
        expectRejected(order, null, 50, 1, product);
        expectRejected(order, product, 50, 0, product);
        expectRejected(order, product, 50, -1, product);
        expectRejected(order, product, -1, 1, product);
        order.newOrderItem(product, 0, 1); // A genuine zero-price purchase is allowed.
        for (int i = 1; i < 10; i++) {
            order.newOrderItem(product, 50, 2);
        }
        check(order.getOrderItems().size() == 10 && order.getOrderTotal() == 900, "Ten valid lines");
        expectRejected(order, product, 50, 1, product);
        check(product.getSalesVolume() == 900, "Rejected lines must not register product sales");
    }

    private static void expectRejected(Order order, Product candidate, int price, int quantity, Product product) {
        int count = order.getOrderItems().size();
        int sales = product.getSalesVolume();
        boolean rejected = false;
        try {
            order.newOrderItem(candidate, price, quantity);
        } catch (IllegalArgumentException ex) {
            rejected = true;
        }
        check(rejected, "Invalid/eleventh line was accepted");
        check(order.getOrderItems().size() == count && product.getSalesVolume() == sales,
                "Rejected addition changed order or product history");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
