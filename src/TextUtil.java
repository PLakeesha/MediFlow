
public class TextUtil {

    public static String pad(String text, int width) {
        if (text == null) text = "";
        if (text.length() > width) {
            return text.substring(0, width - 2) + "..";
        }
        StringBuilder sb = new StringBuilder(text);
        while (sb.length() < width) sb.append(' ');
        return sb.toString();
    }

    
    public static String line(char ch, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) sb.append(ch);
        return sb.toString();
    }

    public static void success(String message) { System.out.println("[SUCCESS] " + message); }
    public static void warning(String message) { System.out.println("[WARNING] " + message); }
    public static void error(String message)   { System.out.println("[ERROR]   " + message); }
    public static void info(String message)    { System.out.println("[INFO]    " + message); }
}
