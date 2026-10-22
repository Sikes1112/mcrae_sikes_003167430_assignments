/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Person;

/**
 *
 * @author kal bugrara
 */
public class Person {

    private String id;
    private String email;
    private String phoneNumber;

    public Person(String id) {
        setPersonId(id);
    }

    public Person(String id, String email, String phoneNumber) {
        setPersonId(id);
        setEmail(email);
        setPhoneNumber(phoneNumber);
    }

    public String getPersonId() {
        return id;
    }

    public void setPersonId(String id) {
        this.id = requireValue(id, "Name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = requireValue(email, "Email");
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = requireValue(phoneNumber, "Phone number");
    }

    private String requireValue(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    public boolean isMatch(String id) {
        if (getPersonId().equals(id)) {
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return getPersonId();
    }
}
