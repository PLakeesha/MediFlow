
public class PatientSchedule {

    private final Patient patient;
    private final Appointment nextAppointment;

    public PatientSchedule(Patient patient, Appointment nextAppointment) {
        this.patient = patient;
        this.nextAppointment = nextAppointment;
    }

    public Patient getPatient()               { return patient; }
    public Appointment getNextAppointment()   { return nextAppointment; }
    public boolean hasAppointment()           { return nextAppointment != null; }
}
