package model;

public class Business {

    private ProductCatalog productCatalog;
    private CustomerDirectory customerDirectory;
    private OrderDirectory orderDirectory;

    public Business() {
        productCatalog = new ProductCatalog();
        customerDirectory = new CustomerDirectory();
        orderDirectory = new OrderDirectory();
    }

    public ProductCatalog getProductCatalog() {
        return productCatalog;
    }

    public CustomerDirectory getCustomerDirectory() {
        return customerDirectory;
    }

    public OrderDirectory getOrderDirectory() {
        return orderDirectory;
    }
}
