package perpus.view;

import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import perpus.dao.PetugasDao;
import perpus.model.Petugas;
import perpus.util.Pesan;
import perpus.util.Sesi;

public class LoginForm extends JFrame {

    private final JTextField tfUsername = new JTextField();
    private final JPasswordField pfPassword = new JPasswordField();
    private final PetugasDao petugasDao = new PetugasDao();

    public LoginForm() {
        super("SIPerpus - Login Petugas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel isi = new JPanel(new GridLayout(0, 2, 8, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        isi.add(new JLabel("Username"));
        isi.add(tfUsername);
        isi.add(new JLabel("Password"));
        isi.add(pfPassword);
        isi.add(new JLabel());
        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> login());
        isi.add(btnLogin);

        setContentPane(isi);
        getRootPane().setDefaultButton(btnLogin);
        setSize(360, 190);
        setLocationRelativeTo(null);
    }

    private void login() {
        String username = tfUsername.getText();
        String password = new String(pfPassword.getPassword());
        if (username.trim().isEmpty() || password.isEmpty()) {
            Pesan.peringatan(this, "Username dan password wajib diisi.");
            return;
        }
        try {
            Petugas p = petugasDao.login(username, password);
            if (p == null) {
                Pesan.peringatan(this, "Username atau password salah.");
                return;
            }
            Sesi.setPetugas(p);
            new MenuUtama().setVisible(true);
            dispose();
        } catch (SQLException e) {
            Pesan.error(this, e);
        }
    }
}
