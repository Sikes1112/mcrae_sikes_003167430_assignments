/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Person;

import java.util.ArrayList;

/**
 *
 * @author kal bugrara
 */
public class PersonDirectory {

      ArrayList<Person> personlist ;

      public PersonDirectory (){

       personlist = new ArrayList();

    }

    public Person newPerson(String id) {

        Person p = new Person(id);
        personlist.add(p);
        return p;
    }

    public Person newPerson(String id, String email, String phoneNumber) {
        if (findPersonByEmail(email) != null) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        Person p = new Person(id, email, phoneNumber);
        personlist.add(p);
        return p;
    }

    public Person findPerson(String id) {

        for (Person p : personlist) {

            if (p.isMatch(id)) {
                return p;
            }
        }
            return null; //not found after going through the whole list
         }

    public ArrayList<Person> getPersonList() {
        return personlist;
    }

    public Person findPersonByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (Person person : personlist) {
            if (person.getEmail() != null
                    && person.getEmail().equalsIgnoreCase(email.trim())) {
                return person;
            }
        }
        return null;
    }

    public boolean removePerson(Person person) {
        return personlist.remove(person);
    }

}
