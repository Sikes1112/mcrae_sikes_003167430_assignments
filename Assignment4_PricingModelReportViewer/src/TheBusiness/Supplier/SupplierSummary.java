package TheBusiness.Supplier;

import TheBusiness.CustomerManagement.CustomerProfile;
import TheBusiness.OrderManagement.Order;
import TheBusiness.OrderManagement.OrderItem;
import TheBusiness.ProductManagement.Product;
import java.util.ArrayList;

/** Sales summary for one supplier, using submitted customer orders. */
public class SupplierSummary {
    private Supplier supplier;
    private int totalSales;
    private int purchasingCustomerCount;
    private double loyaltyScore;
    private double averageSpendingPerCustomer;
    private double top5SalesScore;

    public SupplierSummary(Supplier supplier, ArrayList<CustomerProfile> customers) {
        this.supplier = supplier;
        ArrayList<Product> products = supplier.getProductCatalog().getProductList();
        ArrayList<Integer> customerSpending = new ArrayList<Integer>();
        for (CustomerProfile customer : customers) {
            int spending = 0;
            boolean purchased = false;
            for (Order order : customer.getOrders()) {
                if ("Submitted".equals(order.getStatus())) {
                    for (OrderItem item : order.getOrderItems()) {
                        if (item.getQuantity() > 0 && products.contains(item.getSelectedProduct())) {
                            purchased = true;
                            spending += item.getOrderItemTotal();
                        }
                    }
                }
            }
            totalSales += spending;
            if (purchased) {
                purchasingCustomerCount++;
                customerSpending.add(spending);
            }
        }

        // Keep one spending amount per purchaser; equal amounts remain separate.
        for (int i = 1; i < customerSpending.size(); i++) {
            int current = customerSpending.get(i);
            int j = i - 1;
            while (j >= 0 && customerSpending.get(j) < current) {
                customerSpending.set(j + 1, customerSpending.get(j));
                j--;
            }
            customerSpending.set(j + 1, current);
        }
        int top5Sales = 0;
        for (int i = 0; i < 5 && i < customerSpending.size(); i++) {
            top5Sales += customerSpending.get(i);
        }
        loyaltyScore = customers.isEmpty() ? 0.0 : (double) purchasingCustomerCount / customers.size();
        averageSpendingPerCustomer = purchasingCustomerCount == 0
                ? 0.0 : (double) totalSales / purchasingCustomerCount;
        top5SalesScore = totalSales == 0 ? 0.0 : (double) top5Sales / totalSales;
    }

    public String getSupplierName() {
        return supplier.getName();
    }

    public int getTotalSales() {
        return totalSales;
    }

    public int getPurchasingCustomerCount() {
        return purchasingCustomerCount;
    }

    public double getLoyaltyScore() {
        return loyaltyScore;
    }

    public double getAverageSpendingPerCustomer() {
        return averageSpendingPerCustomer;
    }

    public double getTop5SalesScore() {
        return top5SalesScore;
    }
}
