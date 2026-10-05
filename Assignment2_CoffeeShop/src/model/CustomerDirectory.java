package model;

import java.util.ArrayList;

public class CustomerDirectory {

    private ArrayList<Customer> customerList;

    public CustomerDirectory() {
        customerList = new ArrayList<Customer>();
    }

    public ArrayList<Customer> getCustomerList() {
        return customerList;
    }

    public Customer addCustomer() {
        Customer customer = new Customer();
        customerList.add(customer);
        return customer;
    }

    public void deleteCustomer(Customer customer) {
        customerList.remove(customer);
    }

    public Customer searchCustomerById(int customerId) {
        for (Customer customer : customerList) {
            if (customer.getCustomerId() == customerId) {
                return customer;
            }
        }
        return null;
    }

    public ArrayList<Customer> searchCustomerByName(String name) {
        ArrayList<Customer> matchingCustomers = new ArrayList<Customer>();
        for (Customer customer : customerList) {
            String fullName = customer.getFirstName() + " " + customer.getLastName();
            if (customer.getFirstName().equalsIgnoreCase(name)
                    || customer.getLastName().equalsIgnoreCase(name)
                    || fullName.equalsIgnoreCase(name)) {
                matchingCustomers.add(customer);
            }
        }
        return matchingCustomers;
    }
}
