package campusquest;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

// Shows the player's profile. The player can change character and email here.
public class ProfileFrame extends JFrame implements ActionListener {

    private GameManager game;
    private AuthManager auth;
    private CampusFrame campus;

    private JTextArea infoArea;
    private JComboBox<String> characterBox;
    private JTextField emailField;
    private JButton saveButton;
    private JButton closeButton;

    public ProfileFrame(GameManager game, AuthManager auth, CampusFrame campus) {
        this.game = game;
        this.auth = auth;
        this.campus = campus;

        Player player = game.getPlayer();

        setTitle("Player Profile");
        setSize(420, 430);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(campus);
        setLayout(new BorderLayout(10, 10));

        // Top: the information
        infoArea = new JTextArea(buildInfo());
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Arial", Font.PLAIN, 15));
        infoArea.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        add(infoArea, BorderLayout.NORTH);

        // Middle: change character and email
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Update profile"));
        form.add(new JLabel("Character:"));
        characterBox = new JComboBox<String>(Player.CHARACTERS);
        characterBox.setSelectedItem(player.getCharacter());
        form.add(characterBox);
        form.add(new JLabel("Email:"));
        emailField = new JTextField(player.getEmail());
        form.add(emailField);
        add(form, BorderLayout.CENTER);

        // Bottom: buttons
        JPanel buttons = new JPanel();
        saveButton = new JButton("Save changes");
        closeButton = new JButton("Close");
        buttons.add(saveButton);
        buttons.add(closeButton);
        add(buttons, BorderLayout.SOUTH);

        saveButton.addActionListener(this);
        closeButton.addActionListener(this);

        setVisible(true);
    }

    // The text at the top of the window.
    private String buildInfo() {
        Player player = game.getPlayer();
        GameProgress progress = game.getProgress();

        String text = player.getInfo();
        text = text + "\nRank: #" + game.getLeaderboard().getRank(player.getUsername());
        text = text + "\nChallenges solved: " + progress.getSolvedCount();
        text = text + "\nQuests completed: " + progress.getCompletedQuests().size();
        text = text + "\nHints used: " + progress.getHintsUsed();
        return text;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == saveButton) {
            saveChanges();
        } else if (source == closeButton) {
            dispose();
        }
    }

    private void saveChanges() {
        Player player = game.getPlayer();
        String character = characterBox.getSelectedItem().toString();
        String email = emailField.getText().trim();

        try {
            if (email.equals(player.getEmail())) {
                player.updateProfile(character);              // only the character changed
            } else {
                auth.updateEmail(player.getUsername(), email);
                player.updateProfile(character, email);       // character and email
            }

            game.saveGame();
            campus.refresh();
            infoArea.setText(buildInfo());
            JOptionPane.showMessageDialog(this, "Profile updated!",
                    "Done", JOptionPane.INFORMATION_MESSAGE);

        } catch (InvalidLoginException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Could not update", JOptionPane.ERROR_MESSAGE);
        } catch (FileOperationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "File problem", JOptionPane.ERROR_MESSAGE);
        }
    }
}
