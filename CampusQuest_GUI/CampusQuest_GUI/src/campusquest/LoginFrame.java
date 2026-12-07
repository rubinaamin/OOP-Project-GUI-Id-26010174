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

// The first window: the player logs in here.
public class LoginFrame extends JFrame implements ActionListener {

    private FileManager fileManager;
    private AuthManager auth;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;

    public LoginFrame(FileManager fileManager, AuthManager auth) {
        this.fileManager = fileManager;
        this.auth = auth;

        setTitle("Campus Quest - Login");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);   // open in the middle of the screen
        setLayout(new BorderLayout(10, 10));

        // Title
        JLabel title = new JLabel("CAMPUS QUEST", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(0, 110, 60));
        add(title, BorderLayout.NORTH);

        // The two text boxes
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        form.add(new JLabel("Username:"));
        usernameField = new JTextField();
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        form.add(passwordField);
        add(form, BorderLayout.CENTER);

        // The two buttons
        JPanel buttons = new JPanel();
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");
        buttons.add(loginButton);
        buttons.add(registerButton);
        add(buttons, BorderLayout.SOUTH);

        // Tell the buttons to call actionPerformed() when they are clicked.
        loginButton.addActionListener(this);
        registerButton.addActionListener(this);
        passwordField.addActionListener(this);   // pressing Enter also logs in

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();   // which button was clicked?

        if (source == loginButton || source == passwordField) {
            login();
        } else if (source == registerButton) {
            new RegistrationFrame(fileManager, auth);
            dispose();   // close this window
        }
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        try {
            User user = auth.login(username, password);

            GameManager game;
            if (fileManager.profileExists(user.getUsername())) {
                game = new GameManager(user, fileManager);
            } else {
                String character = chooseCharacter();
                if (character == null) {   // the player pressed Cancel
                    auth.logout();
                    return;
                }
                game = new GameManager(user, character, fileManager);
            }

            game.saveGame();
            new CampusFrame(game, auth, fileManager);
            dispose();

        } catch (InvalidLoginException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Login failed", JOptionPane.ERROR_MESSAGE);
        } catch (FileOperationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "File problem", JOptionPane.ERROR_MESSAGE);
        }
    }

    // A small window with a drop-down list of characters.
    private String chooseCharacter() {
        Object choice = JOptionPane.showInputDialog(this,
                "Welcome! Choose your character:", "New player",
                JOptionPane.QUESTION_MESSAGE, null,
                Player.CHARACTERS, Player.CHARACTERS[0]);

        if (choice == null) {
            return null;
        }
        return choice.toString();
    }
}
