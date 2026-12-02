/**
 * ConsoleUI - the menu interface. It asks the receptionist questions,
 * calls AppointmentManager to do the work, and prints the results.
 */
public class ConsoleUI {

    private final AppointmentManager manager;

    public ConsoleUI(AppointmentManager manager) {
        this.manager = manager;
    }

    // ==================================================================
    // Main menu loop
    // ==================================================================
    public void run() {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = InputHelper.readMenuChoice("Enter your choice (1-10): ");
            System.out.println();
            switch (choice) {
                case 1:  registerPatient();      break;
                case 2:  bookAppointment();      break;
                case 3:  viewWaitingList();      break;
                case 4:  serveNextPatient();     break;
                case 5:  cancelAppointment();    break;
                case 6:  viewAllPatients();      break;
                case 7:  searchPatients();       break;
                case 8:  sortPatients();         break;
                case 9:  undoLastAction();       break;
                case 10:
                    if (InputHelper.readYesNo("Are you sure you want to exit?")) {
                        running = false;
                    }
                    break;
                default:
                    TextUtil.error("Invalid choice. Please enter a number from 1 to 10.");
            }
            // pause after the normal operations so the result can be read
            if (running && choice >= 1 && choice <= 9 && choice != 7 && choice != 8) {
                InputHelper.pause();
            }
        }
        System.out.println();
        System.out.println("Thank you for using MediFlow. Goodbye!");
    }

    private void printMainMenu() {
        String bar = TextUtil.line('=', 40);
        System.out.println();
        System.out.println(bar);
        System.out.println("                MEDIFLOW");
        System.out.println("Smart Healthcare. Smoother Appointments.");
        System.out.println(bar);
        System.out.println();
        System.out.println("1. Register New Patient");
        System.out.println("2. Book Appointment");
        System.out.println("3. View Waiting List");
        System.out.println("4. Serve Next Patient");
        System.out.println("5. Cancel Appointment");
        System.out.println("6. View All Patients");
        System.out.println("7. Search Patients");
        System.out.println("8. Sort Patients");
        System.out.println("9. Undo Last Action");
        System.out.println("10. Exit");
        System.out.println();
        System.out.println(bar);
    }

    private void heading(String title) {
        System.out.println("---- " + title + " ----");
    }

    // ==================================================================
    // 1. Register a new patient
    // ==================================================================
    private void registerPatient() {
        heading("REGISTER NEW PATIENT");
        String name = InputHelper.readName();
        String dob = InputHelper.readDob();
        String gender = InputHelper.readGender();
        String contact = InputHelper.readContact();
        String address = InputHelper.readAddress();
        try {
            Patient p = manager.registerPatient(name, dob, gender, contact, address);
            System.out.println();
            TextUtil.success("Patient registered successfully!");
            System.out.println("  Patient ID : " + p.getPatientId());
            System.out.println("  Name       : " + p.getFullName());
            System.out.println("  Date of birth : " + p.getDateOfBirth() + " (age " + p.getAge() + ")");
            System.out.println("  Gender     : " + p.getGender());
            System.out.println("  Contact    : " + p.getContactNumber());
            System.out.println("  Address    : " + p.getAddress());
        } catch (IllegalArgumentException e) {
            TextUtil.error("Registration failed: " + e.getMessage());
        }
    }

    // ==================================================================
    // 2. Book an appointment
    // ==================================================================
    private void bookAppointment() {
        heading("BOOK APPOINTMENT");
        if (manager.getPatients().isEmpty()) {
            TextUtil.warning("No patients are registered. Register a patient first.");
            return;
        }
        String idText = InputHelper.readLine("Patient ID (e.g. P001)  : ");
        int number = Validator.parseIdNumber(idText, 'P');
        if (number < 0) {
            TextUtil.error("Invalid patient ID format. Example: P001");
            return;
        }
        Patient patient = manager.getPatients().findById(number);
        if (patient == null) {
            TextUtil.error("Patient " + idText.toUpperCase() + " is not registered. Booking cancelled.");
            return;
        }
        TextUtil.info("Booking for " + patient.getPatientId() + " - " + patient.getFullName());
        String date = InputHelper.readDate();
        String time = InputHelper.readTime();
        String reason = InputHelper.readReason();
        int priority = InputHelper.readPriority();
        try {
            Appointment a = manager.bookAppointment(number, date, time, reason, priority);
            System.out.println();
            TextUtil.success("Appointment booked successfully!");
            printAppointmentDetails(a);
            System.out.println("  Queue position : " + manager.getWaitingList().positionOf(a.getAppointmentNumber())
                    + " of " + manager.getWaitingList().size());
        } catch (IllegalArgumentException e) {
            TextUtil.error("Booking failed: " + e.getMessage());
        }
    }

    private void printAppointmentDetails(Appointment a) {
        System.out.println("  Appointment ID : " + a.getAppointmentId());
        System.out.println("  Patient        : " + a.getPatient().getPatientId() + " - " + a.getPatient().getFullName());
        System.out.println("  Date and time  : " + a.getDate() + " " + a.getTime());
        System.out.println("  Reason         : " + a.getReason());
        System.out.println("  Priority       : " + a.getPriorityName().toUpperCase());
        System.out.println("  Status         : " + a.getStatus());
    }

    // ==================================================================
    // 3. View the waiting list
    // ==================================================================
    private void viewWaitingList() {
        heading("WAITING LIST (in service order)");
        manager.getWaitingList().display();
    }

    // ==================================================================
    // 4. Serve the next patient
    // ==================================================================
    private void serveNextPatient() {
        heading("SERVE NEXT PATIENT");
        boolean hadHistory = !manager.getUndoStack().isEmpty();
        Appointment a = manager.serveNext();
        if (a == null) {
            TextUtil.warning("There are no patients waiting.");
            return;
        }
        Patient p = a.getPatient();
        TextUtil.success("Now serving: " + p.getFullName() + " (" + a.getPriorityName().toUpperCase() + ")");
        System.out.println("  Appointment ID : " + a.getAppointmentId());
        System.out.println("  Patient ID     : " + p.getPatientId());
        System.out.println("  Date of birth  : " + p.getDateOfBirth() + " (age " + p.getAge() + ")");
        System.out.println("  Gender         : " + p.getGender());
        System.out.println("  Contact        : " + p.getContactNumber());
        System.out.println("  Address        : " + p.getAddress());
        System.out.println("  Date and time  : " + a.getDate() + " " + a.getTime());
        System.out.println("  Reason         : " + a.getReason());
        System.out.println("  Status         : " + a.getStatus());
        if (hadHistory) {
            TextUtil.info("Serving cannot be undone, so the undo history was cleared.");
        }
        System.out.println();
        System.out.println("Patients still waiting: " + manager.getWaitingList().size());
    }

    // ==================================================================
    // 5. Cancel an appointment
    // ==================================================================
    private void cancelAppointment() {
        heading("CANCEL APPOINTMENT");
        String idText = InputHelper.readLine("Appointment ID (e.g. A001): ");
        int number = Validator.parseIdNumber(idText, 'A');
        if (number < 0) {
            TextUtil.error("Invalid appointment ID format. Example: A001");
            return;
        }
        Appointment a = manager.findAppointment(number);
        if (a == null) {
            TextUtil.error("Appointment " + idText.toUpperCase() + " was not found.");
            return;
        }
        if (a.getStatus().equals(Appointment.SERVED)) {
            TextUtil.error("Appointment " + a.getAppointmentId() + " has already been served and cannot be cancelled.");
            return;
        }
        if (a.getStatus().equals(Appointment.CANCELLED)) {
            TextUtil.warning("Appointment " + a.getAppointmentId() + " is already cancelled.");
            return;
        }
        System.out.println("Appointment details:");
        printAppointmentDetails(a);
        System.out.println();
        if (!InputHelper.readYesNo("Do you really want to cancel this appointment?")) {
            TextUtil.info("Cancellation aborted. The appointment is unchanged.");
            return;
        }
        try {
            manager.cancelAppointment(number);
            TextUtil.success("Appointment " + a.getAppointmentId() + " was cancelled and removed from the waiting list.");
            System.out.println("Patients still waiting: " + manager.getWaitingList().size());
        } catch (IllegalStateException | IllegalArgumentException e) {
            TextUtil.error(e.getMessage());
        }
    }

    // ==================================================================
    // 6. View all patients
    // ==================================================================
    private void viewAllPatients() {
        heading("ALL REGISTERED PATIENTS");
        manager.getPatients().display();
    }

    // ==================================================================
    // 7. Search patients (New Feature 2 - part A)
    // ==================================================================
    private void searchPatients() {
        boolean back = false;
        while (!back) {
            System.out.println();
            heading("SEARCH PATIENTS");
            System.out.println("1. Search by Patient ID  - Linear Search");
            System.out.println("2. Search by Patient ID  - Binary Search");
            System.out.println("3. Search by Patient Name (case-insensitive)");
            System.out.println("4. Back to main menu");
            int choice = InputHelper.readMenuChoice("Enter your choice (1-4): ");
            System.out.println();
            switch (choice) {
                case 1: searchById(false); break;
                case 2: searchById(true);  break;
                case 3: searchByName();    break;
                case 4: back = true;       break;
                default: TextUtil.error("Invalid choice. Please enter a number from 1 to 4.");
            }
        }
    }

    private void searchById(boolean useBinary) {
        if (manager.getPatients().isEmpty()) {
            TextUtil.warning("No patients are registered yet.");
            return;
        }
        String idText = InputHelper.readLine("Enter Patient ID (e.g. P002): ");
        int number = Validator.parseIdNumber(idText, 'P');
        if (number < 0) {
            TextUtil.error("Invalid patient ID format. Example: P002");
            return;
        }
        // The array is a copy of the linked list in registration order. Because IDs are
        // issued in increasing order, it is already sorted by ID - which Binary Search needs.
        Patient[] patients = manager.getPatients().toArray();
        boolean showSteps = patients.length <= 20;
        System.out.println();
        System.out.println(useBinary ? "Binary Search steps:" : "Linear Search steps:");
        int index = useBinary
                ? SearchAlgorithms.binarySearchById(patients, number, showSteps)
                : SearchAlgorithms.linearSearchById(patients, number, showSteps);
        System.out.println("  Comparisons made: " + SearchAlgorithms.getComparisonCount()
                + " (list size: " + patients.length + ")");
        System.out.println();
        if (index < 0) {
            TextUtil.warning("No patient found with ID " + idText.toUpperCase() + ".");
        } else {
            TextUtil.success("Patient found!");
            PatientManagement.printTable(new Patient[] { patients[index] });
        }
    }

    private void searchByName() {
        if (manager.getPatients().isEmpty()) {
            TextUtil.warning("No patients are registered yet.");
            return;
        }
        String keyword = InputHelper.readLine("Enter patient name (or part of it): ");
        if (keyword.isEmpty()) {
            TextUtil.error("Search text cannot be empty.");
            return;
        }
        Patient[] patients = manager.getPatients().toArray();
        boolean showSteps = patients.length <= 20;
        System.out.println();
        System.out.println("Linear Search steps (case-insensitive):");
        int[] matches = SearchAlgorithms.linearSearchByName(patients, keyword, showSteps);
        System.out.println("  Comparisons made: " + SearchAlgorithms.getComparisonCount()
                + " (list size: " + patients.length + ")");
        System.out.println();
        if (matches.length == 0) {
            TextUtil.warning("No patient found matching \"" + keyword + "\".");
        } else {
            Patient[] found = new Patient[matches.length];
            for (int i = 0; i < matches.length; i++) found[i] = patients[matches[i]];
            TextUtil.success(matches.length + " patient(s) found:");
            PatientManagement.printTable(found);
        }
    }

    // ==================================================================
    // 8. Sort patients (New Feature 2 - part B)
    // ==================================================================
    private void sortPatients() {
        boolean back = false;
        while (!back) {
            System.out.println();
            heading("SORT PATIENTS");
            System.out.println("1. Sort by patient name (A-Z)               - Bubble Sort");
            System.out.println("2. Sort by next appointment date and time   - Insertion Sort");
            System.out.println("3. Back to main menu");
            int choice = InputHelper.readMenuChoice("Enter your choice (1-3): ");
            System.out.println();
            switch (choice) {
                case 1: sortByName(); break;
                case 2: sortBySchedule(); break;
                case 3: back = true; break;
                default: TextUtil.error("Invalid choice. Please enter a number from 1 to 3.");
            }
        }
    }

    private void sortByName() {
        if (manager.getPatients().isEmpty()) {
            TextUtil.warning("No patients are registered yet.");
            return;
        }
        Patient[] copy = manager.getPatients().toArray();   // a COPY - the original order is kept
        SortingAlgorithms.bubbleSortByName(copy);
        TextUtil.success("Patients sorted by name (A-Z) using Bubble Sort:");
        PatientManagement.printTable(copy);
        System.out.println("Bubble Sort made " + SortingAlgorithms.getComparisonCount() + " comparisons, "
                + SortingAlgorithms.getSwapCount() + " swaps in " + SortingAlgorithms.getPassCount() + " pass(es).");
        TextUtil.info("The original registration order was not changed.");
    }

    private void sortBySchedule() {
        if (manager.getPatients().isEmpty()) {
            TextUtil.warning("No patients are registered yet.");
            return;
        }
        PatientSchedule[] schedules = manager.buildSchedules();   // a COPY in registration order
        SortingAlgorithms.insertionSortBySchedule(schedules);
        TextUtil.success("Patients sorted by next appointment date/time (earliest first) using Insertion Sort:");
        String border = TextUtil.line('-', 100);
        System.out.println(border);
        System.out.println(TextUtil.pad("No.", 5) + TextUtil.pad("Patient ID", 11) + TextUtil.pad("Full Name", 24)
                + TextUtil.pad("Appt ID", 9) + TextUtil.pad("Date", 12) + TextUtil.pad("Time", 7)
                + TextUtil.pad("Priority", 11) + "Reason");
        System.out.println(border);
        for (int i = 0; i < schedules.length; i++) {
            Patient p = schedules[i].getPatient();
            String row = TextUtil.pad(String.valueOf(i + 1), 5) + TextUtil.pad(p.getPatientId(), 11)
                    + TextUtil.pad(p.getFullName(), 24);
            if (schedules[i].hasAppointment()) {
                Appointment a = schedules[i].getNextAppointment();
                row += TextUtil.pad(a.getAppointmentId(), 9) + TextUtil.pad(a.getDate(), 12)
                        + TextUtil.pad(a.getTime(), 7) + TextUtil.pad(a.getPriorityName(), 11) + a.getReason();
            } else {
                row += "-- no active appointment --";
            }
            System.out.println(row);
        }
        System.out.println(border);
        System.out.println("Insertion Sort made " + SortingAlgorithms.getComparisonCount() + " comparisons and "
                + SortingAlgorithms.getSwapCount() + " shifts.");
        TextUtil.info("Rule: if a patient has several waiting appointments, the EARLIEST one is used.");
        TextUtil.info("Patients without an appointment are listed last, in registration order.");
        TextUtil.info("The original registration order was not changed.");
    }

    // ==================================================================
    // 9. Undo last action (Stack)
    // ==================================================================
    private void undoLastAction() {
        heading("UNDO LAST ACTION");
        Stack history = manager.getUndoStack();
        if (history.isEmpty()) {
            TextUtil.warning("Nothing to undo. (Serving a patient clears the undo history.)");
            return;
        }
        System.out.println("Undo history (newest first):");
        history.display();
        System.out.println();
        if (!InputHelper.readYesNo("Undo the most recent action?")) {
            TextUtil.info("Undo cancelled.");
            return;
        }
        try {
            TextUtil.success(manager.undoLast());
            System.out.println("Remaining undo history: " + history.size() + " action(s).");
        } catch (IllegalStateException e) {
            TextUtil.error(e.getMessage());
        }
    }
}
