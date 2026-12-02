/**
 * AppointmentManager - the "brain" of the system.
 * It owns every data structure and contains the business rules, so the
 * console menu (ConsoleUI) only has to ask questions and print results.
 *
 *   patients     -> PatientManagement (linked list)  : registered patients
 *   registry     -> AppointmentRegistry (linked list): every appointment ever booked
 *   waitingList  -> PriorityQueue                    : appointments waiting to be served
 *   undoStack    -> Stack                            : reversible actions
 */
public class AppointmentManager {

    private final PatientManagement patients = new PatientManagement();
    private final AppointmentRegistry registry = new AppointmentRegistry();
    private final PriorityQueue waitingList = new PriorityQueue();
    private final Stack undoStack = new Stack();

    private int nextPatientNumber = 1;       // IDs are never re-used
    private int nextAppointmentNumber = 1;
    private int nextSequenceNumber = 1;      // arrival order for FIFO

    public PatientManagement getPatients() { return patients; }
    public PriorityQueue getWaitingList()  { return waitingList; }
    public Stack getUndoStack()            { return undoStack; }

    // ------------------------------------------------------------------
    // Feature 1: register a patient
    // ------------------------------------------------------------------
    /** Registers a patient. Throws IllegalArgumentException if any detail is invalid or a duplicate. */
    public Patient registerPatient(String name, String dateOfBirth, String gender, String contact, String address) {
        name = Validator.clean(name);
        address = Validator.clean(address);
        if (!Validator.isValidName(name))       throw new IllegalArgumentException("Invalid name.");
        if (!Validator.isValidDob(dateOfBirth)) throw new IllegalArgumentException("Date of birth must be a real date (yyyy-MM-dd), not in the future.");
        if (gender == null)                     throw new IllegalArgumentException("Invalid gender.");
        if (!Validator.isValidContact(contact)) throw new IllegalArgumentException("Contact number must be 10 digits and start with 0.");
        if (!Validator.isValidAddress(address)) throw new IllegalArgumentException("Invalid address.");
        if (patients.isDuplicate(name, contact)) {
            throw new IllegalArgumentException("A patient with the same name and contact number is already registered.");
        }

        Patient patient = new Patient(nextPatientNumber++, name, dateOfBirth, gender, contact, address);
        patients.insert(patient);
        undoStack.push(new UndoAction(UndoAction.Type.REGISTER_PATIENT, patient, null));
        return patient;
    }

    // ------------------------------------------------------------------
    // Feature 2: book an appointment
    // ------------------------------------------------------------------
    /** Books an appointment. Throws IllegalArgumentException if anything is invalid. */
    public Appointment bookAppointment(int patientNumber, String date, String time, String reason, int priority) {
        Patient patient = patients.findById(patientNumber);
        if (patient == null) throw new IllegalArgumentException("Patient ID P" + String.format("%03d", patientNumber)
                + " is not registered.");
        reason = Validator.clean(reason);
        if (!Validator.isValidDate(date))        throw new IllegalArgumentException("Invalid date. Use yyyy-MM-dd.");
        if (!Validator.isValidTime(time))        throw new IllegalArgumentException("Invalid time. Use HH:mm (24-hour).");
        if (!Validator.isValidReason(reason))    throw new IllegalArgumentException("Reason must be 3-60 characters.");
        if (!Validator.isValidPriority(priority)) throw new IllegalArgumentException("Priority must be 1, 2 or 3.");
        if (hasWaitingAppointmentAt(patient, date, time)) {
            throw new IllegalArgumentException("This patient already has a waiting appointment at that date and time.");
        }

        Appointment appointment = new Appointment(nextAppointmentNumber++, patient, date, time,
                reason, priority, nextSequenceNumber++);
        registry.insert(appointment);
        waitingList.enqueue(appointment);
        undoStack.push(new UndoAction(UndoAction.Type.BOOK_APPOINTMENT, null, appointment));
        return appointment;
    }

    private boolean hasWaitingAppointmentAt(Patient patient, String date, String time) {
        Appointment[] waiting = waitingList.toArray();
        for (int i = 0; i < waiting.length; i++) {
            if (waiting[i].getPatient().getIdNumber() == patient.getIdNumber()
                    && waiting[i].getDate().equals(date) && waiting[i].getTime().equals(time)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Feature 4: serve the next patient
    // ------------------------------------------------------------------
    /** Serves the highest-priority waiting patient. Returns null if nobody is waiting. */
    public Appointment serveNext() {
        Appointment appointment = waitingList.dequeue();
        if (appointment == null) return null;
        appointment.setStatus(Appointment.SERVED);
        // A served patient cannot be "un-served", and older history entries may
        // refer to this appointment. To keep Undo safe, the history is cleared.
        undoStack.clear();
        return appointment;
    }

    // ------------------------------------------------------------------
    // Feature 5: cancel an appointment
    // ------------------------------------------------------------------
    /** Looks up any appointment (waiting, served or cancelled) by its number. */
    public Appointment findAppointment(int appointmentNumber) {
        return registry.findByNumber(appointmentNumber);
    }

    /** Cancels a WAITING appointment. Throws if it is unknown, served or already cancelled. */
    public Appointment cancelAppointment(int appointmentNumber) {
        Appointment appointment = registry.findByNumber(appointmentNumber);
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment not found.");
        }
        if (appointment.getStatus().equals(Appointment.SERVED)) {
            throw new IllegalStateException("Appointment " + appointment.getAppointmentId()
                    + " has already been served and cannot be cancelled.");
        }
        if (appointment.getStatus().equals(Appointment.CANCELLED)) {
            throw new IllegalStateException("Appointment " + appointment.getAppointmentId()
                    + " is already cancelled.");
        }
        waitingList.remove(appointmentNumber);
        appointment.setStatus(Appointment.CANCELLED);
        undoStack.push(new UndoAction(UndoAction.Type.CANCEL_APPOINTMENT, null, appointment));
        return appointment;
    }

    // ------------------------------------------------------------------
    // Bonus: undo the last action
    // ------------------------------------------------------------------
    /**
     * Reverses the most recent action on the undo stack.
     * Returns a confirmation message. Throws IllegalStateException when the
     * stack is empty or the action can no longer be reversed safely.
     */
    public String undoLast() {
        UndoAction action = undoStack.peek();
        if (action == null) {
            throw new IllegalStateException("There is nothing to undo.");
        }

        String message;
        switch (action.getType()) {
            case REGISTER_PATIENT: {
                Patient patient = action.getPatient();
                if (hasWaitingAppointments(patient)) {
                    undoStack.pop();
                    throw new IllegalStateException("Patient " + patient.getPatientId()
                            + " has waiting appointments, so the registration cannot be undone safely."
                            + " This history entry was discarded.");
                }
                patients.delete(patient.getIdNumber());
                message = "Undo successful: registration of " + patient.getPatientId()
                        + " (" + patient.getFullName() + ") was removed.";
                break;
            }
            case BOOK_APPOINTMENT: {
                Appointment appointment = action.getAppointment();
                if (waitingList.remove(appointment.getAppointmentNumber()) == null) {
                    undoStack.pop();
                    throw new IllegalStateException("Appointment " + appointment.getAppointmentId()
                            + " is no longer waiting, so the booking cannot be undone safely."
                            + " This history entry was discarded.");
                }
                registry.delete(appointment.getAppointmentNumber());
                message = "Undo successful: booking " + appointment.getAppointmentId()
                        + " for " + appointment.getPatient().getFullName() + " was removed.";
                break;
            }
            default: { // CANCEL_APPOINTMENT
                Appointment appointment = action.getAppointment();
                if (!appointment.getStatus().equals(Appointment.CANCELLED)
                        || patients.findById(appointment.getPatient().getIdNumber()) == null) {
                    undoStack.pop();
                    throw new IllegalStateException("Appointment " + appointment.getAppointmentId()
                            + " cannot be restored safely. This history entry was discarded.");
                }
                appointment.setStatus(Appointment.WAITING);
                // The ORIGINAL arrival sequence number is kept, so the appointment
                // returns to exactly the position it had before it was cancelled.
                waitingList.enqueue(appointment);
                message = "Undo successful: appointment " + appointment.getAppointmentId()
                        + " was restored to the waiting list (queue position "
                        + waitingList.positionOf(appointment.getAppointmentNumber()) + ").";
                break;
            }
        }
        undoStack.pop();   // the entry is removed only after the undo worked
        return message;
    }

    private boolean hasWaitingAppointments(Patient patient) {
        Appointment[] waiting = waitingList.toArray();
        for (int i = 0; i < waiting.length; i++) {
            if (waiting[i].getPatient().getIdNumber() == patient.getIdNumber()) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Support for "Sort by appointment date and time"
    // ------------------------------------------------------------------
    /**
     * Builds one PatientSchedule per patient (registration order).
     * RULE: if a patient has several waiting appointments, the one with the
     * EARLIEST date/time is used ("next active appointment").
     */
    public PatientSchedule[] buildSchedules() {
        Patient[] allPatients = patients.toArray();
        Appointment[] waiting = waitingList.toArray();
        PatientSchedule[] result = new PatientSchedule[allPatients.length];
        for (int i = 0; i < allPatients.length; i++) {
            Appointment earliest = null;
            for (int j = 0; j < waiting.length; j++) {
                if (waiting[j].getPatient().getIdNumber() == allPatients[i].getIdNumber()) {
                    if (earliest == null
                            || waiting[j].getDateTimeKey().compareTo(earliest.getDateTimeKey()) < 0) {
                        earliest = waiting[j];
                    }
                }
            }
            result[i] = new PatientSchedule(allPatients[i], earliest);
        }
        return result;
    }
}
