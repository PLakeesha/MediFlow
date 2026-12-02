
public class Stack {

    private static class Node {
        UndoAction data;
        Node next;
        Node(UndoAction data) { this.data = data; }
    }

    private Node top;
    private int size;

   
    public void push(UndoAction action) {
        Node node = new Node(action);
        node.next = top;
        top = node;
        size++;
    }

    
    public UndoAction pop() {
        if (top == null) return null;
        UndoAction result = top.data;
        top = top.next;
        size--;
        return result;
    }

    
    public UndoAction peek() {
        return top == null ? null : top.data;
    }

   
    public void clear() {
        top = null;
        size = 0;
    }

    public boolean isEmpty() { return size == 0; }
    public int size()        { return size; }

    
    public void display() {
        if (isEmpty()) {
            System.out.println("(undo history is empty)");
            return;
        }
        Node current = top;
        int number = 1;
        while (current != null) {
            String marker = (number == 1) ? "  <-- will be undone next" : "";
            System.out.println("  " + number + ". " + current.data.describe() + marker);
            current = current.next;
            number++;
        }
    }
}
