package model;
public class Applicant {
    private int applicantId;
    private String firstName;
    private String lastName;
    private String passportNumber;
    private String nationality;
    private String contactEmail;
    private String contactPhone;

    public Applicant(int id, String fn, String ln, String pass, String nat, String email, String phone) {
        this.applicantId = id;
        this.firstName = fn;
        this.lastName = ln;
        this.passportNumber = pass;
        this.nationality = nat;
        this.contactEmail = email;
        this.contactPhone = phone;
    }

    public int getApplicantId() { return applicantId;}
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getName() { return firstName; }
    public String getFullName() { return firstName + " " + lastName;}
    public String getPassportNumber() { return passportNumber;}
    public String getNationality() { return nationality;}
    public String getContactEmail() { return contactEmail;}
    public String getContactPhone() { return contactPhone;}
    public int setApplicantId(int elem) { return this.applicantId = elem;}
    
    public String setFullName(String elem, String elem2) { 
            this.firstName = elem;
            this.lastName = elem2;
        return this.firstName + " " + this.lastName;
    }
    public String setPassportNumber(String elem) { return this.passportNumber = elem;}
    public String setNationality(String elem) { return this.nationality = elem;}
    public String setContactEmail(String elem) { return this.contactEmail = elem;}
    public String setContactPhone(String elem) { return this.contactPhone = elem;}
}
