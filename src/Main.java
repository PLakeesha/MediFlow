
public class Main {

    public static void main(String[] args) {
        AppointmentManager manager = new AppointmentManager();

        if (args.length > 0 && args[0].equals("--demo")) {
            loadDemoData(manager);
            TextUtil.info("Demo data loaded: 6 patients and 7 appointments.");
        }

        new ConsoleUI(manager).run();
    }

    
    private static void loadDemoData(AppointmentManager m) {
        m.registerPatient("Nimal Perera",     "1981-04-12", "Male",   "0771234567", "12 Lake Road, Negombo");
        m.registerPatient("Kamala Silva",     "1994-08-23", "Female", "0712345678", "45 Main Street, Colombo");
        m.registerPatient("Ruwan Fernando",   "1998-02-09", "Male",   "0753456789", "7 Temple Lane, Kandy");
        m.registerPatient("Anusha de Mel",    "1965-11-30", "Female", "0764567890", "88 Beach Road, Galle");
        m.registerPatient("amal jayasinghe",  "2007-06-17", "Male",   "0705678901", "23 Hill Street, Kurunegala");
        m.registerPatient("Chathuri Weerasinghe", "1972-01-05", "Female", "0786789012", "5 Park Avenue, Matara");

        m.bookAppointment(1, "2026-12-05", "09:30", "Routine check-up",   Appointment.NORMAL);
        m.bookAppointment(2, "2026-12-04", "10:00", "High fever",         Appointment.URGENT);
        m.bookAppointment(3, "2026-12-05", "08:15", "Chest pain",         Appointment.EMERGENCY);
        m.bookAppointment(4, "2026-12-06", "11:00", "Blood pressure test", Appointment.NORMAL);
        m.bookAppointment(5, "2026-12-03", "14:30", "Severe accident injury", Appointment.EMERGENCY);
        m.bookAppointment(2, "2026-12-08", "09:00", "Follow-up visit",    Appointment.NORMAL);
        m.bookAppointment(6, "2026-12-04", "15:45", "Asthma attack",      Appointment.URGENT);

        // Demo data should not be undoable, so start with a clean history
        m.getUndoStack().clear();
    }
}
