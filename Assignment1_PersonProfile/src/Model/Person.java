package Model;

public class Person {

    private String name;
    private String age;
    private String email;
    private String phone;
    private String occupation;

    public Person() {
    }

    public Person(String name, String age, String email, String phone, String occupation) {
        this.name = name;
        this.age = age;
        this.email = email;
        this.phone = phone;
        this.occupation = occupation;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }
}
