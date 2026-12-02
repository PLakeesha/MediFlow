/**
 * Patient - represents one registered patient.
 * The numeric part of the ID is stored separately so that IDs can be
 * compared as numbers (needed for Binary Search).
 */
public class Patient {

    private final int idNumber;        // e.g. 3
    private final String patientId;    // e.g. "P003"
    private final String fullName;
    private final String dateOfBirth;   // yyyy-MM-dd
    private final String gender;
    private final String contactNumber;
    private final String address;

    public Patient(int idNumber, String fullName, String dateOfBirth, String gender,
                   String contactNumber, String address) {
        this.idNumber = idNumber;
        this.patientId = String.format("P%03d", idNumber);
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.contactNumber = contactNumber;
        this.address = address;
    }

    public int getIdNumber()        { return idNumber; }
    public String getPatientId()    { return patientId; }
    public String getFullName()     { return fullName; }
    public String getDateOfBirth()   { return dateOfBirth; }
    public int getAge()             { return Validator.ageFromDob(dateOfBirth); }  // worked out from the date of birth
    public String getGender()       { return gender; }
    public String getContactNumber(){ return contactNumber; }
    public String getAddress()      { return address; }
}
