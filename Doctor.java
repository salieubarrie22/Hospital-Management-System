package hms;

public class Doctor extends Person{
    private final String specialization;
    public Doctor(String id, String name, String specialization, String phone) {
        super(id, name, phone);
        this.specialization = specialization;
    }
    @Override
    public String getRole() {return "Doctor";}

    public String getSpecialization() {
        return specialization;
    }
}
