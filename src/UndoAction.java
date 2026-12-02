
public class UndoAction {

    public enum Type { REGISTER_PATIENT, BOOK_APPOINTMENT, CANCEL_APPOINTMENT }

    private final Type type;
    private final Patient patient;          // used by REGISTER_PATIENT
    private final Appointment appointment;  // used by BOOK_APPOINTMENT and CANCEL_APPOINTMENT

    public UndoAction(Type type, Patient patient, Appointment appointment) {
        this.type = type;
        this.patient = patient;
        this.appointment = appointment;
    }

    public Type getType()               { return type; }
    public Patient getPatient()         { return patient; }
    public Appointment getAppointment() { return appointment; }

    /** Short text shown to the receptionist. */
    public String describe() {
        switch (type) {
            case REGISTER_PATIENT:
                return "Registered patient " + patient.getPatientId() + " (" + patient.getFullName() + ")";
            case BOOK_APPOINTMENT:
                return "Booked appointment " + appointment.getAppointmentId() + " for "
                        + appointment.getPatient().getFullName();
            default:
                return "Cancelled appointment " + appointment.getAppointmentId() + " for "
                        + appointment.getPatient().getFullName();
        }
    }
}
