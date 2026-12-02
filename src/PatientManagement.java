
 
public class PatientManagement {

   
    private static class Node {
        Patient data;
        Node next;
        Node(Patient data) { this.data = data; }
    }

    private Node head;   
    private Node tail;   
    private int size;

    
    public void insert(Patient patient) {
        Node node = new Node(patient);
        if (head == null) {
            head = node;
            tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    
    public boolean delete(int idNumber) {
        Node previous = null;
        Node current = head;
        while (current != null) {
            if (current.data.getIdNumber() == idNumber) {
                if (previous == null) head = current.next;   
                else previous.next = current.next;
                if (current == tail) tail = previous;        
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    
    public Patient findById(int idNumber) {
        Node current = head;
        while (current != null) {
            if (current.data.getIdNumber() == idNumber) return current.data;
            current = current.next;
        }
        return null;
    }

    
    public boolean isDuplicate(String fullName, String contactNumber) {
        Node current = head;
        while (current != null) {
            if (current.data.getFullName().equalsIgnoreCase(fullName)
                    && current.data.getContactNumber().equals(contactNumber)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public boolean isEmpty() { return size == 0; }
    public int size()        { return size; }

    
    public Patient[] toArray() {
        Patient[] result = new Patient[size];
        Node current = head;
        int i = 0;
        while (current != null) {
            result[i++] = current.data;
            current = current.next;
        }
        return result;
    }

    
    public void display() {
        if (isEmpty()) {
            System.out.println("[WARNING] No patients are registered yet.");
            return;
        }
        printTable(toArray());
        System.out.println("Total patients: " + size);
    }

    
    public static void printTable(Patient[] patients) {
        String border = TextUtil.line('-', 110);
        System.out.println(border);
        System.out.println(TextUtil.pad("Patient ID", 11) + TextUtil.pad("Full Name", 26)
                + TextUtil.pad("Date of Birth", 15) + TextUtil.pad("Gender", 8)
                + TextUtil.pad("Contact", 13) + "Address");
        System.out.println(border);
        for (int i = 0; i < patients.length; i++) {
            Patient p = patients[i];
            System.out.println(TextUtil.pad(p.getPatientId(), 11)
                    + TextUtil.pad(p.getFullName(), 26)
                    + TextUtil.pad(p.getDateOfBirth(), 15)
                    + TextUtil.pad(p.getGender(), 8)
                    + TextUtil.pad(p.getContactNumber(), 13)
                    + p.getAddress());
        }
        System.out.println(border);
    }
}
