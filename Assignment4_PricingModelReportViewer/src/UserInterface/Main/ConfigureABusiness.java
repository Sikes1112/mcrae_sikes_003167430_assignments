/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package UserInterface.Main;

import MarketingManagement.MarketingPersonProfile;
import TheBusiness.Business.Business;
import TheBusiness.CustomerManagement.CustomerProfile;
import TheBusiness.OrderManagement.Order;
import TheBusiness.Personnel.Person;
import TheBusiness.ProductManagement.Product;
import TheBusiness.ProductManagement.ProductCatalog;
import TheBusiness.SalesManagement.SalesPersonProfile;
import TheBusiness.Supplier.Supplier;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Creates one fresh, reproducible Assignment 4 business for the Swing application.
 */
class ConfigureABusiness {

    static Business initialize() {
        Business business = new Business("INFO 5100 Pricing Business");
        populateSuppliers(business);
        populateProducts(business);
        populateCustomers(business);
        populateOrders(business);

        // Keep the instructor's existing login accounts while the role UI is retained.
        Person salesPerson = business.getPersonDirectory().newPerson("Xerox sales");
        SalesPersonProfile salesProfile = business.getSalesPersonDirectory()
                .newSalesPersonProfile(salesPerson);
        business.getUserAccountDirectory().newUserAccount(salesProfile, "Sales", "XXXX");
        Person marketingPerson = business.getPersonDirectory().newPerson("Xerox marketing");
        MarketingPersonProfile marketingProfile = business.getMarketingPersonDirectory()
                .newMarketingPersonProfile(marketingPerson);
        business.getUserAccountDirectory().newUserAccount(marketingProfile, "Marketing", "XXXX");
        return business;
    }

    private static void populateSuppliers(Business business) {
        for (int s = 0; s < 50; s++) {
            business.getSupplierDirectory().newSupplier(
                    String.format(Locale.US, "Supplier %02d", s + 1));
        }
    }

    private static void populateProducts(Business business) {
        ArrayList<Supplier> suppliers = business.getSupplierDirectory().getSuplierList();
        for (int s = 0; s < 30; s++) {
            ProductCatalog catalog = suppliers.get(s).getProductCatalog();
            for (int p = 0; p < 50; p++) {
                int targetPrice = 100 + 10 * s + 2 * p;
                String name = String.format(Locale.US, "Product S%02d P%02d", s + 1, p + 1);
                catalog.newProduct(name, targetPrice - 20, targetPrice + 20, targetPrice);
            }
        }
    }

    private static void populateCustomers(Business business) {
        for (int c = 0; c < 300; c++) {
            Person person = business.getPersonDirectory().newPerson(
                    String.format(Locale.US, "Customer %03d", c + 1));
            business.getCustomerDirectory().newCustomerProfile(person);
        }
    }

    private static void populateOrders(Business business) {
        ArrayList<CustomerProfile> customers = business.getCustomerDirectory().getCustomerList();
        ArrayList<Supplier> suppliers = business.getSupplierDirectory().getSuplierList();
        for (int c = 0; c < customers.size(); c++) {
            int orderCount = 1 + c % 3;
            for (int o = 0; o < orderCount; o++) {
                Order order = business.getMasterOrderList().newOrder(customers.get(c));
                int itemCount = 1 + (c + 3 * o) % 10;
                for (int i = 0; i < itemCount; i++) {
                    Supplier supplier = suppliers.get((c + o + i) % 30);
                    Product product = supplier.getProductCatalog().getProductList()
                            .get((7 * c + 11 * o + 13 * i) % 50);
                    int quantity = 1 + (c + 2 * o + i) % 5;
                    int actualPrice = product.getTargetPrice() + 10 * ((c + o + i) % 3 - 1);
                    order.newOrderItem(product, actualPrice, quantity);
                }
                order.Submit();
            }
        }
    }
}
