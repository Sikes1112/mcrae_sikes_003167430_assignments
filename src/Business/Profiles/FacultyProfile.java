package Business.Profiles;

import Business.Person.Person;

/**
 * Profile used by faculty user accounts.
 */
public class FacultyProfile extends Profile {

    public FacultyProfile(Person person) {
        super(person);
    }

    @Override
    public String getRole() {
        return "Faculty";
    }
}
