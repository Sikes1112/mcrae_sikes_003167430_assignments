package Business.Profiles;

import Business.Business;
import Business.Person.Person;
import java.util.ArrayList;

/**
 * Directory of faculty profiles for the business.
 */
public class FacultyDirectory {

    private Business business;
    private ArrayList<FacultyProfile> facultylist;

    public FacultyDirectory(Business business) {
        this.business = business;
        facultylist = new ArrayList();
    }

    public FacultyProfile newFacultyProfile(Person person) {
        FacultyProfile faculty = new FacultyProfile(person);
        facultylist.add(faculty);
        return faculty;
    }

    public FacultyProfile findFaculty(String id) {
        for (FacultyProfile faculty : facultylist) {
            if (faculty.isMatch(id)) {
                return faculty;
            }
        }
        return null;
    }

    public ArrayList<FacultyProfile> getFacultyList() {
        return facultylist;
    }
}
