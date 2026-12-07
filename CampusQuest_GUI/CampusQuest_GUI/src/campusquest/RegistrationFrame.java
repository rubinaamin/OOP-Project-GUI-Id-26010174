package campusquest;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

// The window for creating a new account.
public class RegistrationFrame extends JFrame implements ActionListener {

    private FileManager fileManager;
    private AuthManager auth;

    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JButton registerButton;
    private JButton backButton;

    public RegistrationFrame(FileManager fileManager, AuthManager auth) {
        this.fileManager = fileManager;
        this.auth = auth;

        setTitle("Campus Quest - Register");
        setSize(480, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Title
        JLabel title = new JLabel("CREATE ACCOUNT", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(0, 110, 60));
        add(title, BorderLayout.NORTH);

        // The four text boxes
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(15, 30, 5, 30));
        form.add(new JLabel("Username:"));
        usernameField = new JTextField();
        form.add(usernameField);
        form.add(new JLabel("Email:"));
        emailField = new JTextField();
        form.add(emailField);
        form.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        form.add(passwordField);
        form.add(new JLabel("Confirm password:"));
        confirmField = new JPasswordField();
        form.add(confirmField);
        add(form, BorderLayout.CENTER);

        // Rules + buttons at the bottom
        JPanel bottom = new JPanel(new BorderLayout());
        JLabel rules = new JLabel("<html><center>Username: 3-15 letters, numbers or _<br>"
                + "Password: 8+ characters with uppercase, lowercase,<br>"
                + "a number and a special character (example: Good@123)</center></html>",
                JLabel.CENTER);
        bottom.add(rules, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        registerButton = new JButton("Register");
        backButton = new JButton("Back to Login");
        buttons.add(registerButton);
        buttons.add(backButton);
        bottom.add(buttons, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        registerButton.addActionListener(this);
        backButton.addActionListener(this);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == registerButton) {
            register();
        } else if (source == backButton) {
            new LoginFrame(fileManager, auth);
            dispose();
        }
    }

    private void register() {
        String username = usernameField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "The two passwords do not match.",
                    "Registration failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            auth.register(username, email, password);
            JOptionPane.showMessageDialog(this,
                    "Registration successful! You can log in now.",
                    "Done", JOptionPane.INFORMATION_MESSAGE);
            new LoginFrame(fileManager, auth);
            dispose();

        } catch (InvalidLoginException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Registration failed", JOptionPane.ERROR_MESSAGE);
        } catch (FileOperationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "File problem", JOptionPane.ERROR_MESSAGE);
        }
    }
}
