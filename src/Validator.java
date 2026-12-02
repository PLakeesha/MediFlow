
public class Validator {

    
    public static String clean(String text) {
        if (text == null) return "";
        return text.trim().replaceAll("\\s+", " ");
    }

    
    public static boolean isValidName(String name) {
        if (name == null) return false;
        String t = clean(name);
        if (t.length() < 2 || t.length() > 50) return false;
        boolean hasLetter = false;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (Character.isLetter(c)) hasLetter = true;
            else if (c != ' ' && c != '.' && c != '\'' && c != '-') return false;
        }
        return hasLetter;
    }

    
    public static boolean isValidDob(String dob) {
        if (dob == null || dob.length() != 10) return false;
        if (dob.charAt(4) != '-' || dob.charAt(7) != '-') return false;
        String y = dob.substring(0, 4), m = dob.substring(5, 7), d = dob.substring(8, 10);
        if (!allDigits(y) || !allDigits(m) || !allDigits(d)) return false;
        int year = Integer.parseInt(y), month = Integer.parseInt(m), day = Integer.parseInt(d);
        if (year < 1900 || month < 1 || month > 12) return false;
        if (day < 1 || day > daysInMonth(year, month)) return false;
        java.time.LocalDate birth = java.time.LocalDate.of(year, month, day);
        if (birth.isAfter(java.time.LocalDate.now())) return false;
        return ageFromDob(dob) <= 120;
    }

    
    public static int ageFromDob(String dob) {
        return java.time.Period.between(java.time.LocalDate.parse(dob), java.time.LocalDate.now()).getYears();
    }

    
    public static String parseGender(String text) {
        if (text == null) return null;
        String t = text.trim().toLowerCase();
        if (t.equals("m") || t.equals("male")) return "Male";
        if (t.equals("f") || t.equals("female")) return "Female";
        if (t.equals("o") || t.equals("other")) return "Other";
        return null;
    }

    
    public static boolean isValidContact(String contact) {
        if (contact == null) return false;
        return contact.length() == 10 && contact.charAt(0) == '0' && allDigits(contact);
    }

    
    public static boolean isValidAddress(String address) {
        if (address == null) return false;
        String t = clean(address);
        return t.length() >= 3 && t.length() <= 80;
    }

    
    public static boolean isValidReason(String reason) {
        if (reason == null) return false;
        String t = clean(reason);
        return t.length() >= 3 && t.length() <= 60;
    }

    
    public static boolean isValidPriority(int priority) {
        return priority >= Appointment.EMERGENCY && priority <= Appointment.NORMAL;
    }

    
    public static boolean isValidDate(String date) {
        if (date == null || date.length() != 10) return false;
        if (date.charAt(4) != '-' || date.charAt(7) != '-') return false;
        String y = date.substring(0, 4);
        String m = date.substring(5, 7);
        String d = date.substring(8, 10);
        if (!allDigits(y) || !allDigits(m) || !allDigits(d)) return false;
        int year = Integer.parseInt(y);
        int month = Integer.parseInt(m);
        int day = Integer.parseInt(d);
        if (year < 2000 || year > 2100) return false;
        if (month < 1 || month > 12) return false;
        return day >= 1 && day <= daysInMonth(year, month);
    }

    
    public static boolean isValidTime(String time) {
        if (time == null || time.length() != 5 || time.charAt(2) != ':') return false;
        String h = time.substring(0, 2);
        String m = time.substring(3, 5);
        if (!allDigits(h) || !allDigits(m)) return false;
        int hour = Integer.parseInt(h);
        int minute = Integer.parseInt(m);
        return hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59;
    }

   
    public static int parseIdNumber(String text, char prefix) {
        if (text == null) return -1;
        String t = text.trim();
        if (t.length() > 0 && Character.toUpperCase(t.charAt(0)) == Character.toUpperCase(prefix)) {
            t = t.substring(1);
        }
        if (t.length() == 0 || t.length() > 6 || !allDigits(t)) return -1;
        int number = Integer.parseInt(t);
        return number >= 1 ? number : -1;
    }

    private static boolean allDigits(String text) {
        if (text.length() == 0) return false;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) < '0' || text.charAt(i) > '9') return false;
        }
        return true;
    }

    private static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    private static int daysInMonth(int year, int month) {
        switch (month) {
            case 2:  return isLeapYear(year) ? 29 : 28;
            case 4: case 6: case 9: case 11: return 30;
            default: return 31;
        }
    }
}
