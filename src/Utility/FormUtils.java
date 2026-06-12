package Utility;

import java.util.HashMap;
import javax.swing.JFrame;

public class FormUtils {
    private static final HashMap<String, JFrame> formsMap = new HashMap<>();

    public static void openForm(String formName, JFrame formInstance) {
        JFrame existing = formsMap.get(formName);
        if (existing == null || !existing.isVisible()) {
            formsMap.put(formName, formInstance);
            formInstance.setVisible(true);
        } else {
            existing.toFront();
        }
    }

    public static String getPath(String relativePath) {
        return System.getProperty("user.dir") + "\\src\\" + relativePath;
    }

    public static String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return lastDot != -1 ? fileName.substring(lastDot) : "";
    }
}
