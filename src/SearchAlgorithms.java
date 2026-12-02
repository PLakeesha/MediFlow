
public class SearchAlgorithms {

    private static int comparisonCount = 0;

    public static int getComparisonCount() {
        return comparisonCount;
    }

    
    public static int linearSearchById(Patient[] patients, int idNumber, boolean showSteps) {
        comparisonCount = 0;
        for (int i = 0; i < patients.length; i++) {
            comparisonCount++;
            boolean match = patients[i].getIdNumber() == idNumber;
            if (showSteps) {
                System.out.println("  Step " + comparisonCount + ": check position " + (i + 1) + " -> "
                        + patients[i].getPatientId() + (match ? "  MATCH" : "  no match"));
            }
            if (match) return i;
        }
        return -1;
    }

   
    public static int binarySearchById(Patient[] patients, int idNumber, boolean showSteps) {
        comparisonCount = 0;
        int low = 0;
        int high = patients.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            comparisonCount++;
            int midId = patients[mid].getIdNumber();
            if (showSteps) {
                System.out.println("  Step " + comparisonCount + ": low=" + (low + 1) + ", high=" + (high + 1)
                        + ", middle=" + (mid + 1) + " -> " + patients[mid].getPatientId()
                        + (midId == idNumber ? "  MATCH"
                           : (idNumber < midId ? "  target is smaller, search the LEFT half"
                                               : "  target is larger, search the RIGHT half")));
            }
            if (midId == idNumber) {
                return mid;
            } else if (idNumber < midId) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return -1;
    }

    
    public static int[] linearSearchByName(Patient[] patients, String keyword, boolean showSteps) {
        comparisonCount = 0;
        String wanted = keyword.trim().toLowerCase();
        int[] found = new int[patients.length];
        int foundCount = 0;
        for (int i = 0; i < patients.length; i++) {
            comparisonCount++;
            boolean match = patients[i].getFullName().toLowerCase().contains(wanted);
            if (showSteps) {
                System.out.println("  Step " + comparisonCount + ": " + patients[i].getFullName()
                        + (match ? "  MATCH" : "  no match"));
            }
            if (match) found[foundCount++] = i;
        }
        int[] result = new int[foundCount];
        for (int i = 0; i < foundCount; i++) result[i] = found[i];
        return result;
    }
}
