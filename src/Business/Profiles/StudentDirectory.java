/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Business.Profiles;

import Business.Person.Person;

import java.util.ArrayList;

/**
 *
 * @author kal bugrara
 */
public class StudentDirectory {


    ArrayList<StudentProfile> studentlist;

    public StudentDirectory() {

     studentlist = new ArrayList();

    }

    public StudentProfile newStudentProfile(Person p) {

        StudentProfile sp = new StudentProfile(p);
        studentlist.add(sp);
        return sp;
    }

    public StudentProfile findStudent(String id) {

        for (StudentProfile sp : studentlist) {

            if (sp.isMatch(id)) {
                return sp;
            }
        }
            return null; //not found after going through the whole list
         }

    public StudentProfile findStudentByNuid(String nuid) {
        if (nuid == null) {
            return null;
        }
        for (StudentProfile student : studentlist) {
            if (student.getNuid() != null
                    && student.getNuid().equalsIgnoreCase(nuid.trim())) {
                return student;
            }
        }
        return null;
    }

    public void assignNuid(StudentProfile student, String nuid) {
        if (student == null || !studentlist.contains(student)) {
            throw new IllegalArgumentException("Select a valid student.");
        }
        if (student.getNuid() != null) {
            throw new IllegalArgumentException(
                    "This student already has an NUID.");
        }
        if (findStudentByNuid(nuid) != null) {
            throw new IllegalArgumentException("NUID is already assigned.");
        }
        student.setNuid(nuid);
    }

    public boolean removeStudentProfile(StudentProfile student) {
        return studentlist.remove(student);
    }

    public ArrayList<StudentProfile> getStudentList() {
        return studentlist;
    }

}
