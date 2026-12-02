
public class SortingAlgorithms {

    private static int comparisonCount = 0;
    private static int swapCount = 0;
    private static int passCount = 0;

    public static int getComparisonCount() { return comparisonCount; }
    public static int getSwapCount()       { return swapCount; }
    public static int getPassCount()       { return passCount; }

    private static void resetCounters() {
        comparisonCount = 0;
        swapCount = 0;
        passCount = 0;
    }


    private static int compareByName(Patient a, Patient b) {
        int result = a.getFullName().compareToIgnoreCase(b.getFullName());
        if (result != 0) return result;
        return a.getIdNumber() - b.getIdNumber();
    }

    
    private static int compareBySchedule(PatientSchedule a, PatientSchedule b) {
        if (!a.hasAppointment() && !b.hasAppointment()) return 0;
        if (!a.hasAppointment()) return 1;
        if (!b.hasAppointment()) return -1;
        return a.getNextAppointment().getDateTimeKey().compareTo(b.getNextAppointment().getDateTimeKey());
    }

    
    public static void bubbleSortByName(Patient[] patients) {
        resetCounters();
        int n = patients.length;
        for (int pass = 0; pass < n - 1; pass++) {
            boolean swapped = false;
            passCount++;
            for (int i = 0; i < n - 1 - pass; i++) {
                comparisonCount++;
                if (compareByName(patients[i], patients[i + 1]) > 0) {
                    Patient temp = patients[i];
                    patients[i] = patients[i + 1];
                    patients[i + 1] = temp;
                    swapCount++;
                    swapped = true;
                }
            }
            if (!swapped) break;   // already sorted - no need for more passes
        }
    }

   
    public static void insertionSortBySchedule(PatientSchedule[] schedules) {
        resetCounters();
        for (int i = 1; i < schedules.length; i++) {
            PatientSchedule key = schedules[i];
            int j = i - 1;
            passCount++;
            
            while (j >= 0) {
                comparisonCount++;
                if (compareBySchedule(schedules[j], key) > 0) {
                    schedules[j + 1] = schedules[j];
                    swapCount++;     // counts one shift
                    j--;
                } else {
                    break;
                }
            }
            schedules[j + 1] = key;
        }
    }
}
