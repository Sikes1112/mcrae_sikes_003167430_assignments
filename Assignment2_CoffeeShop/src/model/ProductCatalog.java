package model;

import java.util.ArrayList;

public class ProductCatalog {

    private ArrayList<Product> productList;

    public ProductCatalog() {
        productList = new ArrayList<Product>();
    }

    public ArrayList<Product> getProductList() {
        return productList;
    }

    public Product addProduct() {
        Product product = new Product();
        productList.add(product);
        return product;
    }

    public void deleteProduct(Product product) {
        productList.remove(product);
    }

    public Product searchProductById(int productId) {
        for (Product product : productList) {
            if (product.getProductId() == productId) {
                return product;
            }
        }
        return null;
    }
}
