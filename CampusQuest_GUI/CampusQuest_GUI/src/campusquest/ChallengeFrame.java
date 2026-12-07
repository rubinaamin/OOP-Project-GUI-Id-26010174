package campusquest;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Timer;

// The window where the player solves one challenge.
// A Timer ticks every second. It counts down the time limit of timed challenges
// and the "memorize" time of memory challenges.
public class ChallengeFrame extends JFrame implements ActionListener {

    private GameManager game;
    private Challenge challenge;
    private CampusFrame campus;

    private JTextArea questionArea;
    private JTextField answerField;
    private JButton submitButton;
    private JButton hintButton;
    private JButton closeButton;
    private JLabel timerLabel;
    private JLabel feedbackLabel;

    private Timer timer;
    private int previewSecondsLeft;
    private boolean previewing;   // true while a memory sequence is being shown

    public ChallengeFrame(GameManager game, Challenge challenge, CampusFrame campus) {
        this.game = game;
        this.challenge = challenge;
        this.campus = campus;

        setTitle(challenge.getChallengeType() + " Challenge");
        setSize(560, 440);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(campus);
        setLayout(new BorderLayout(10, 10));

        // ----- The question -----
        questionArea = new JTextArea();
        questionArea.setEditable(false);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setFont(new Font("Arial", Font.PLAIN, 16));
        questionArea.setMargin(new Insets(10, 10, 10, 10));
        add(new JScrollPane(questionArea), BorderLayout.CENTER);

        // ----- Bottom: timer, answer box, buttons, feedback -----
        JPanel bottom = new JPanel(new GridLayout(4, 1, 5, 5));
        bottom.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        timerLabel = new JLabel("", JLabel.CENTER);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        bottom.add(timerLabel);

        JPanel answerRow = new JPanel(new BorderLayout(5, 5));
        answerRow.add(new JLabel("Your answer:"), BorderLayout.WEST);
        answerField = new JTextField();
        answerRow.add(answerField, BorderLayout.CENTER);
        bottom.add(answerRow);

        JPanel buttons = new JPanel();
        submitButton = new JButton("Submit");
        hintButton = new JButton("Hint (-" + GameManager.HINT_COST + " points)");
        closeButton = new JButton("Close");
        buttons.add(submitButton);
        buttons.add(hintButton);
        buttons.add(closeButton);
        bottom.add(buttons);

        feedbackLabel = new JLabel(" ", JLabel.CENTER);
        feedbackLabel.setForeground(Color.RED);
        bottom.add(feedbackLabel);

        add(bottom, BorderLayout.SOUTH);

        submitButton.addActionListener(this);
        hintButton.addActionListener(this);
        closeButton.addActionListener(this);
        answerField.addActionListener(this);   // pressing Enter also submits

        // ----- Start the challenge -----
        if (challenge.getPreviewSeconds() > 0) {
            // Memory challenge: show the sequence first, hide it later.
            previewing = true;
            previewSecondsLeft = challenge.getPreviewSeconds();
            questionArea.setText(challenge.getDisplayText() + "\n\n" + challenge.getPreviewText());
            setAnswerEnabled(false);
            timerLabel.setText("Memorize! Hiding in " + previewSecondsLeft + " seconds");
        } else {
            previewing = false;
            questionArea.setText(challenge.getDisplayText());
            challenge.startTimer();
            if (challenge.getTimeLimit() > 0) {
                timerLabel.setText("Time left: " + challenge.getTimeLimit() + " seconds");
            } else {
                timerLabel.setText("No time limit");
            }
        }

        timer = new Timer(1000, this);   // calls actionPerformed() every second
        timer.start();

        setVisible(true);
    }

    // Turns the answer box and the buttons on or off.
    private void setAnswerEnabled(boolean enabled) {
        answerField.setEnabled(enabled);
        submitButton.setEnabled(enabled);
        hintButton.setEnabled(enabled);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == timer) {
            tick();
        } else if (source == submitButton || source == answerField) {
            submitAnswer();
        } else if (source == hintButton) {
            useHint();
        } else if (source == closeButton) {
            dispose();
        }
    }

    // Runs once every second.
    private void tick() {
        if (previewing) {
            previewSecondsLeft--;
            if (previewSecondsLeft > 0) {
                timerLabel.setText("Memorize! Hiding in " + previewSecondsLeft + " seconds");
            } else {
                // Hide the sequence and let the player answer.
                previewing = false;
                questionArea.setText(challenge.getDisplayText()
                        + "\n\nThe sequence is hidden. Type it back from memory!");
                setAnswerEnabled(true);
                timerLabel.setText("Go!");
                challenge.startTimer();
            }
        } else if (challenge.getTimeLimit() > 0) {
            int secondsLeft = challenge.getTimeLimit() - challenge.getSecondsTaken();
            if (secondsLeft > 0) {
                timerLabel.setText("Time left: " + secondsLeft + " seconds");
            } else {
                timerLabel.setText("Time is up!");
                feedbackLabel.setText("Time is up! Close this window and try again.");
                setAnswerEnabled(false);
                timer.stop();
            }
        }
    }

    private void submitAnswer() {
        String answer = answerField.getText().trim();

        if (challenge.isTimeUp()) {
            feedbackLabel.setText("Time is up! Close this window and try again.");
            return;
        }

        try {
            boolean correct = game.submitAnswer(challenge, answer);

            if (correct) {
                showMessages();
                saveGame();
                dispose();
            } else {
                feedbackLabel.setText("Incorrect. Try again!");
                answerField.setText("");
            }
        } catch (InvalidInputException ex) {
            feedbackLabel.setText(ex.getMessage());
        }
    }

    private void useHint() {
        if (!game.canAffordHint()) {
            feedbackLabel.setText("You need at least " + GameManager.HINT_COST
                    + " points to get a hint.");
            return;
        }

        String hint = game.useHint(challenge);
        saveGame();
        campus.refresh();   // the score went down, so update the main window

        JOptionPane.showMessageDialog(this,
                "Hint: " + hint + "\n(" + GameManager.HINT_COST + " points were deducted)",
                "Hint", JOptionPane.INFORMATION_MESSAGE);
    }

    // Shows the news (points earned, quest complete, new location...) in one window.
    private void showMessages() {
        ArrayList<String> messages = game.takeMessages();

        String text = "";
        for (String message : messages) {
            text = text + message + "\n";
        }
        JOptionPane.showMessageDialog(this, text, "Well done!", JOptionPane.INFORMATION_MESSAGE);
    }

    private void saveGame() {
        try {
            game.saveGame();
        } catch (FileOperationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "File problem", JOptionPane.ERROR_MESSAGE);
        }
    }

    // dispose() closes the window. We also stop the timer and tell the main window.
    @Override
    public void dispose() {
        timer.stop();
        super.dispose();
        campus.challengeClosed();
    }
}
