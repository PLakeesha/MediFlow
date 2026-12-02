import java.util.Scanner;

/**
 * InputHelper - reads and validates everything the receptionist types.
 * Every reader keeps asking until the input is valid, so wrong input can
 * never crash the program.
 */
public class InputHelper {

    private static final Scanner scanner = new Scanner(System.in);

    /** Reads one line of text. If the input stream ends, the program exits cleanly. */
    public static String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("[INFO]    Input ended. Closing the program.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    /** Reads a menu choice. Returns -1 if the text is not a whole number. */
    public static int readMenuChoice(String prompt) {
        String text = readLine(prompt);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static void pause() {
        readLine("\nPress ENTER to continue...");
    }

    /** Asks a yes/no question. */
    public static boolean readYesNo(String prompt) {
        while (true) {
            String text = readLine(prompt + " (y/n): ").toLowerCase();
            if (text.equals("y") || text.equals("yes")) return true;
            if (text.equals("n") || text.equals("no")) return false;
            TextUtil.error("Please type y or n.");
        }
    }

    public static String readName() {
        while (true) {
            String text = readLine("Full name                 : ");
            if (text.isEmpty()) {
                TextUtil.error("Name cannot be empty.");
            } else if (!Validator.isValidName(text)) {
                TextUtil.error("Name must be 2-50 characters (letters, spaces, . ' - only).");
            } else {
                return Validator.clean(text);
            }
        }
    }

    public static String readDob() {
        while (true) {
            String text = readLine("Date of birth (yyyy-MM-dd): ");
            if (Validator.isValidDob(text)) return text;
            TextUtil.error("Enter a real date of birth as yyyy-MM-dd (not in the future, at most 120 years ago).");
        }
    }

    public static String readGender() {
        while (true) {
            String text = readLine("Gender (M/F/O)            : ");
            String gender = Validator.parseGender(text);
            if (gender != null) return gender;
            TextUtil.error("Enter M for Male, F for Female or O for Other.");
        }
    }

    public static String readContact() {
        while (true) {
            String text = readLine("Contact number (10 digits): ");
            if (Validator.isValidContact(text)) return text;
            TextUtil.error("Contact number must be 10 digits and start with 0 (e.g. 0771234567).");
        }
    }

    public static String readAddress() {
        while (true) {
            String text = readLine("Address                   : ");
            if (Validator.isValidAddress(text)) return Validator.clean(text);
            TextUtil.error("Address must be 3-80 characters and cannot be empty.");
        }
    }

    public static String readDate() {
        while (true) {
            String text = readLine("Appointment date (yyyy-MM-dd): ");
            if (Validator.isValidDate(text)) return text;
            TextUtil.error("Invalid date. Use the format yyyy-MM-dd, e.g. 2026-12-05.");
        }
    }

    public static String readTime() {
        while (true) {
            String text = readLine("Appointment time (HH:mm, 24h): ");
            if (Validator.isValidTime(text)) return text;
            TextUtil.error("Invalid time. Use the format HH:mm, e.g. 09:30 or 14:45.");
        }
    }

    public static String readReason() {
        while (true) {
            String text = readLine("Reason for visit            : ");
            if (Validator.isValidReason(text)) return Validator.clean(text);
            TextUtil.error("Reason must be 3-60 characters and cannot be empty.");
        }
    }

    public static int readPriority() {
        System.out.println("Priority:  1 = Emergency   2 = Urgent   3 = Normal");
        while (true) {
            String text = readLine("Select priority (1-3)       : ");
            try {
                int priority = Integer.parseInt(text);
                if (Validator.isValidPriority(priority)) return priority;
            } catch (NumberFormatException e) {
                // falls through to the error message below
            }
            TextUtil.error("Invalid priority. Enter 1, 2 or 3.");
        }
    }
}
