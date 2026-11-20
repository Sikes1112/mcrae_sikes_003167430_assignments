/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Profiles;

import Business.Person.Person;

/**
 *
 * @author kal bugrara
 */
public class EmployeeProfile extends Profile {

    private String employeeId;

    public EmployeeProfile(Person p) {

        super(p);

    }

    public EmployeeProfile(Person p, String employeeId) {
        super(p);
        setEmployeeId(employeeId);
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID is required.");
        }
        this.employeeId = employeeId.trim();
    }

    @Override
    public String getRole(){
        return  "Admin";
    }

}
