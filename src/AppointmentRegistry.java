/**
 * AppointmentRegistry - a linked list holding EVERY appointment ever booked
 * (waiting, served or cancelled).
 *
 * The waiting list (PriorityQueue) only contains waiting appointments, so this
 * registry is needed to tell the receptionist whether an appointment ID is
 * unknown, already served or already cancelled.
 */
public class AppointmentRegistry {

    private static class Node {
        Appointment data;
        Node next;
        Node(Appointment data) { this.data = data; }
    }

    private Node head;
    private Node tail;
    private int size;

    /** insert(): adds an appointment at the end. O(1) */
    public void insert(Appointment appointment) {
        Node node = new Node(appointment);
        if (head == null) {
            head = node;
            tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    /** search(): finds an appointment by its number, or null. O(n) */
    public Appointment findByNumber(int appointmentNumber) {
        Node current = head;
        while (current != null) {
            if (current.data.getAppointmentNumber() == appointmentNumber) return current.data;
            current = current.next;
        }
        return null;
    }

    /** delete(): removes an appointment (only used when a booking is undone). O(n) */
    public boolean delete(int appointmentNumber) {
        Node previous = null;
        Node current = head;
        while (current != null) {
            if (current.data.getAppointmentNumber() == appointmentNumber) {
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

    public int size() { return size; }
}
