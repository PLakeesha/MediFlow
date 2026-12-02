
public class Appointment {

    
    public static final int EMERGENCY = 1;
    public static final int URGENT = 2;
    public static final int NORMAL = 3;

    
    public static final String WAITING = "Waiting";
    public static final String SERVED = "Served";
    public static final String CANCELLED = "Cancelled";

    private final int appointmentNumber;  
    private final String appointmentId;    
    private final Patient patient;
    private final String date;             
    private final String time;             
    private final String reason;
    private final int priority;
    private final int sequenceNumber;      
    private String status;

    public Appointment(int appointmentNumber, Patient patient, String date, String time,
                       String reason, int priority, int sequenceNumber) {
        this.appointmentNumber = appointmentNumber;
        this.appointmentId = String.format("A%03d", appointmentNumber);
        this.patient = patient;
        this.date = date;
        this.time = time;
        this.reason = reason;
        this.priority = priority;
        this.sequenceNumber = sequenceNumber;
        this.status = WAITING;
    }

    public int getAppointmentNumber() { return appointmentNumber; }
    public String getAppointmentId()  { return appointmentId; }
    public Patient getPatient()       { return patient; }
    public String getDate()           { return date; }
    public String getTime()           { return time; }
    public String getReason()         { return reason; }
    public int getPriority()          { return priority; }
    public int getSequenceNumber()    { return sequenceNumber; }
    public String getStatus()         { return status; }
    public void setStatus(String status) { this.status = status; }

    /** Text name of the priority level. */
    public String getPriorityName() {
        return priorityName(priority);
    }

    public static String priorityName(int priority) {
        switch (priority) {
            case EMERGENCY: return "Emergency";
            case URGENT:    return "Urgent";
            default:        return "Normal";
        }
    }

    
    public String getDateTimeKey() {
        return date + " " + time;
    }
}
