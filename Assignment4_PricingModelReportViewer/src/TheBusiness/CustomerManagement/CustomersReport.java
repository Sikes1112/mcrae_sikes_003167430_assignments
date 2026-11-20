/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package TheBusiness.CustomerManagement;

import java.util.ArrayList;

/**
 *
 * @author kal bugrara
 */
public class CustomersReport {
    ArrayList<CustomerSummary> customerlist;
    
    public CustomersReport() {
        customerlist = new ArrayList<CustomerSummary>();
    }

    public void addCustomerSummary(CustomerSummary cs) {
        customerlist.add(cs);
    }

    public ArrayList<CustomerSummary> getCustomerSummaries() {
        return customerlist;
    }

    public void sortByTotalSales() {
        for (int i = 1; i < customerlist.size(); i++) {
            CustomerSummary current = customerlist.get(i);
            int j = i - 1;
            // Shift lower totals only, so ties retain customer directory order.
            while (j >= 0 && customerlist.get(j).getTotalSales() < current.getTotalSales()) {
                customerlist.set(j + 1, customerlist.get(j));
                j--;
            }
            customerlist.set(j + 1, current);
        }
    }
}
