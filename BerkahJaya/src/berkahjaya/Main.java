package berkahjaya;

import berkahjaya.ui.LoginForm;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | IllegalAccessException |
                 InstantiationException | UnsupportedLookAndFeelException e) {
            // gunakan default jika gagal
        }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
