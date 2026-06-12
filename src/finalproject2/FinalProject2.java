package finalproject2;

import Utilities.LoginForm;
import javax.swing.*;

public class FinalProject2 {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
