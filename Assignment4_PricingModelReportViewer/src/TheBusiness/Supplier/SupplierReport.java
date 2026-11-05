package TheBusiness.Supplier;

import TheBusiness.Business.Business;
import TheBusiness.CustomerManagement.CustomerProfile;
import java.util.ArrayList;

/** Builds one summary for every supplier, retaining directory order. */
public class SupplierReport {
    private ArrayList<SupplierSummary> supplierSummaries;

    public SupplierReport(Business business) {
        supplierSummaries = new ArrayList<SupplierSummary>();
        ArrayList<CustomerProfile> customers = business.getCustomerDirectory().getCustomerList();
        for (Supplier supplier : business.getSupplierDirectory().getSuplierList()) {
            supplierSummaries.add(new SupplierSummary(supplier, customers));
        }
    }

    public ArrayList<SupplierSummary> getSupplierSummaries() {
        return supplierSummaries;
    }
}
