
public class PriorityQueue {

    private static class Node {
        Appointment data;
        Node next;
        Node(Appointment data) { this.data = data; }
    }

    private Node head;   // front = next patient to serve
    private int size;

    /** Returns true if appointment a must be served BEFORE appointment b. */
    private boolean comesBefore(Appointment a, Appointment b) {
        if (a.getPriority() != b.getPriority()) {
            return a.getPriority() < b.getPriority();        // higher priority first
        }
        return a.getSequenceNumber() < b.getSequenceNumber(); // tie -> first come, first served
    }

    public void enqueue(Appointment appointment) {
        Node newNode = new Node(appointment);
        if (head == null || comesBefore(appointment, head.data)) {
            newNode.next = head;      // goes to the very front
            head = newNode;
        } else {
            Node current = head;
            // move forward while the next node must still stay in front of the new one
            while (current.next != null && !comesBefore(appointment, current.next.data)) {
                current = current.next;
            }
            newNode.next = current.next;
            current.next = newNode;
        }
        size++;
    }

    
    public Appointment dequeue() {
        if (head == null) return null;
        Appointment result = head.data;
        head = head.next;
        size--;
        return result;
    }

    
    public Appointment peek() {
        return head == null ? null : head.data;
    }

    
    public Appointment remove(int appointmentNumber) {
        Node previous = null;
        Node current = head;
        while (current != null) {
            if (current.data.getAppointmentNumber() == appointmentNumber) {
                if (previous == null) head = current.next;
                else previous.next = current.next;
                size--;
                return current.data;
            }
            previous = current;
            current = current.next;
        }
        return null;
    }

    
    public int positionOf(int appointmentNumber) {
        Node current = head;
        int position = 1;
        while (current != null) {
            if (current.data.getAppointmentNumber() == appointmentNumber) return position;
            current = current.next;
            position++;
        }
        return -1;
    }

    public boolean isEmpty() { return size == 0; }
    public int size()        { return size; }

    
    public Appointment[] toArray() {
        Appointment[] result = new Appointment[size];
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
            System.out.println("[WARNING] The waiting list is empty.");
            return;
        }
        String border = TextUtil.line('-', 104);
        System.out.println(border);
        System.out.println(TextUtil.pad("Pos", 5) + TextUtil.pad("Appt ID", 9)
                + TextUtil.pad("Patient ID", 11) + TextUtil.pad("Patient Name", 22)
                + TextUtil.pad("Date", 12) + TextUtil.pad("Time", 7)
                + TextUtil.pad("Reason", 24) + "Priority");
        System.out.println(border);
        Node current = head;
        int position = 1;
        while (current != null) {
            Appointment a = current.data;
            System.out.println(TextUtil.pad(String.valueOf(position), 5)
                    + TextUtil.pad(a.getAppointmentId(), 9)
                    + TextUtil.pad(a.getPatient().getPatientId(), 11)
                    + TextUtil.pad(a.getPatient().getFullName(), 22)
                    + TextUtil.pad(a.getDate(), 12)
                    + TextUtil.pad(a.getTime(), 7)
                    + TextUtil.pad(a.getReason(), 24)
                    + a.getPriorityName().toUpperCase());
            current = current.next;
            position++;
        }
        System.out.println(border);
        System.out.println("Patients waiting: " + size);
    }
}
