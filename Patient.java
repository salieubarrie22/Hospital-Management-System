package hms;

public class Patient extends Person {
    private final String gender;
    private final int age;
    private final String address;
    private final String bloodGroup;

    public Patient(String id, String name, String gender, int age,
                   String phone, String address, String bloodGroup) {
        super(id, name, phone);
        this.gender = gender;
        this.age = age;
        this.address = address;
        this.bloodGroup = bloodGroup;
    }

    @Override
    public String getRole() {return "Patient";}
    public String getGender() {return gender;}
    public int getAge() {return age;}
    public String getAddress() {return address;}
    public String getBloodGroup() {return bloodGroup;}
}
