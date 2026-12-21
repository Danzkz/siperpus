package perpus;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import perpus.view.LoginForm;

/** Titik masuk aplikasi SIPerpus. */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // tetap memakai tampilan bawaan Swing
        }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
