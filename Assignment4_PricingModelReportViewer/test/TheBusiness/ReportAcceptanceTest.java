package TheBusiness;

import TheBusiness.Business.Business;
import TheBusiness.CustomerManagement.CustomerProfile;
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
        check(new ProductsReport(new Business("Empty")).getProductSummaries().isEmpty(), "Empty report");
        System.out.println("PASS: product fixture, stable ties, numeric prices, unsold/zero-price products and legacy APIs");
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

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
