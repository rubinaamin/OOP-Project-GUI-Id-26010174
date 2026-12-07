package campusquest;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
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

// The main window. Left side: the campus map. Right side: the challenges of the
// chosen location. Bottom: menu buttons.
public class CampusFrame extends JFrame implements ActionListener {

    private GameManager game;
    private AuthManager auth;
    private FileManager fileManager;

    private JLabel infoLabel;
    private JPanel locationPanel;
    private JPanel challengePanel;

    // One button for each location, and one for each challenge being shown.
    private ArrayList<JButton> locationButtons;
    private ArrayList<JButton> challengeButtons;
    private ArrayList<Challenge> shownChallenges;

    private CampusLocation selectedLocation;   // the location the player clicked
    private boolean challengeOpen;             // true while a challenge window is open

    private JButton profileButton;
    private JButton questsButton;
    private JButton achievementsButton;
    private JButton historyButton;
    private JButton leaderboardButton;
    private JButton logoutButton;

    public CampusFrame(GameManager game, AuthManager auth, FileManager fileManager) {
        this.game = game;
        this.auth = auth;
        this.fileManager = fileManager;

        locationButtons = new ArrayList<JButton>();
        challengeButtons = new ArrayList<JButton>();
        shownChallenges = new ArrayList<Challenge>();
        selectedLocation = null;
        challengeOpen = false;

        setTitle("Campus Quest");
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ----- Top: player information -----
        JPanel header = new JPanel();
        header.setBackground(new Color(0, 110, 60));
        infoLabel = new JLabel();
        infoLabel.setForeground(Color.WHITE);
        infoLabel.setFont(new Font("Arial", Font.BOLD, 16));
        header.add(infoLabel);
        add(header, BorderLayout.NORTH);

        // ----- Center: map (left) and challenges (right) -----
        JPanel center = new JPanel(new GridLayout(1, 2, 10, 10));
        center.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        locationPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        locationPanel.setBorder(BorderFactory.createTitledBorder("Campus Map (click a location)"));
        for (CampusLocation location : game.getLocations()) {
            JButton button = new JButton(location.getName());
            button.addActionListener(this);
            locationButtons.add(button);
            locationPanel.add(button);
        }
        center.add(locationPanel);

        challengePanel = new JPanel(new GridLayout(0, 1, 5, 5));
        challengePanel.setBorder(BorderFactory.createTitledBorder("Challenges"));
        center.add(challengePanel);

        add(center, BorderLayout.CENTER);

        // ----- Bottom: menu buttons -----
        JPanel menu = new JPanel();
        profileButton = makeMenuButton("Profile", menu);
        questsButton = makeMenuButton("Quests", menu);
        achievementsButton = makeMenuButton("Achievements", menu);
        historyButton = makeMenuButton("History", menu);
        leaderboardButton = makeMenuButton("Leaderboard", menu);
        logoutButton = makeMenuButton("Logout", menu);
        add(menu, BorderLayout.SOUTH);

        refresh();
        setVisible(true);
    }

    // Makes a button, connects it to this window and puts it on the panel.
    private JButton makeMenuButton(String text, JPanel panel) {
        JButton button = new JButton(text);
        button.addActionListener(this);
        panel.add(button);
        return button;
    }

    // Updates everything on the screen. Other windows call this after a change.
    public void refresh() {
        Player player = game.getPlayer();
        int rank = game.getLeaderboard().getRank(player.getUsername());

        infoLabel.setText(player.getUsername() + " (" + player.getCharacter() + ")"
                + "   |   Score: " + player.getScore()
                + "   |   Level: " + player.getLevel()
                + "   |   Rank: #" + rank);

        // Locked or unlocked text on every location button
        ArrayList<CampusLocation> locations = game.getLocations();
        for (int i = 0; i < locations.size(); i++) {
            CampusLocation location = locations.get(i);
            JButton button = locationButtons.get(i);

            if (game.getProgress().isLocationUnlocked(location.getName())) {
                button.setText(location.getName() + " - Unlocked");
            } else {
                button.setText(location.getName() + " - Locked ("
                        + location.getRequiredPoints() + " points)");
            }
        }

        showChallenges();
    }

    // Called by ChallengeFrame when it closes.
    public void challengeClosed() {
        challengeOpen = false;
        refresh();
    }

    // Fills the right side with the challenges of the chosen location.
    private void showChallenges() {
        challengePanel.removeAll();
        challengeButtons.clear();
        shownChallenges.clear();

        if (selectedLocation == null) {
            challengePanel.add(new JLabel("Click a location on the left to begin."));
        } else {
            String name = selectedLocation.getName();
            challengePanel.add(new JLabel(name + ": " + selectedLocation.getDescription()));

            Quest quest = game.getQuestForLocation(name);
            if (quest != null) {
                String questStatus = "In progress";
                if (game.getProgress().isQuestCompleted(quest.getTitle())) {
                    questStatus = "Completed";
                }
                challengePanel.add(new JLabel("Quest: " + quest.getTitle()
                        + " [" + questStatus + "] reward " + quest.getRewardPoints() + " points"));
            }

            for (Challenge challenge : game.getChallengesForLocation(name)) {
                String status = "Not solved";
                if (game.getProgress().isChallengeSolved(challenge.getId())) {
                    status = "Solved";
                }
                JButton button = new JButton(challenge.getChallengeType()
                        + " (" + challenge.getPoints() + " points) - " + status);
                button.addActionListener(this);
                challengeButtons.add(button);
                shownChallenges.add(challenge);
                challengePanel.add(button);
            }
        }

        challengePanel.revalidate();
        challengePanel.repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        // Was a location button clicked?
        for (int i = 0; i < locationButtons.size(); i++) {
            if (source == locationButtons.get(i)) {
                openLocation(i);
                return;
            }
        }

        // Was a challenge button clicked?
        for (int i = 0; i < challengeButtons.size(); i++) {
            if (source == challengeButtons.get(i)) {
                openChallenge(shownChallenges.get(i));
                return;
            }
        }

        // Otherwise it was one of the menu buttons.
        if (source == profileButton) {
            new ProfileFrame(game, auth, this);
        } else if (source == questsButton) {
            showQuests();
        } else if (source == achievementsButton) {
            showAchievements();
        } else if (source == historyButton) {
            showHistory();
        } else if (source == leaderboardButton) {
            new LeaderboardFrame(game, this);
        } else if (source == logoutButton) {
            logout();
        }
    }

    private void openLocation(int index) {
        if (challengeOpen) {
            showChallengeOpenMessage();
            return;
        }

        try {
            selectedLocation = game.getLocation(index);   // throws an exception if locked
            showChallenges();
        } catch (LocationUnavailableException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Location locked", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void openChallenge(Challenge challenge) {
        if (challengeOpen) {
            showChallengeOpenMessage();
            return;
        }

        if (game.getProgress().isChallengeSolved(challenge.getId())) {
            JOptionPane.showMessageDialog(this, "You already solved this challenge.",
                    "Solved", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        challengeOpen = true;
        new ChallengeFrame(game, challenge, this);
    }

    private void showChallengeOpenMessage() {
        JOptionPane.showMessageDialog(this, "Please finish or close the open challenge first.",
                "Challenge open", JOptionPane.INFORMATION_MESSAGE);
    }

    private void logout() {
        if (challengeOpen) {
            showChallengeOpenMessage();
            return;
        }

        try {
            game.saveGame();
        } catch (FileOperationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "File problem", JOptionPane.ERROR_MESSAGE);
        }

        auth.logout();
        new LoginFrame(fileManager, auth);
        dispose();
    }

    // ----- Quests, achievements and history are shown in a small text window -----

    private void showQuests() {
        String text = "";
        for (Quest quest : game.getQuests()) {
            String location = quest.getLocationName();
            int solved = game.countSolvedAt(location);
            int total = game.getChallengesForLocation(location).size();

            String status = "In progress: " + solved + "/" + total + " challenges solved";
            if (game.getProgress().isQuestCompleted(quest.getTitle())) {
                status = "Completed";
            }

            text = text + quest.getTitle() + " (" + location + ")\n";
            text = text + "   " + quest.getDescription() + "\n";
            text = text + "   Reward: " + quest.getRewardPoints() + " points | " + status + "\n\n";
        }
        showText("Quests", text);
    }

    private void showAchievements() {
        String text = "";
        for (Achievement achievement : game.getAchievements()) {
            String status = "Locked";
            if (achievement.isUnlocked()) {
                status = "UNLOCKED";
            }
            text = text + achievement.getName() + " - " + status + "\n";
            text = text + "   " + achievement.getDescription() + "\n\n";
        }
        showText("Achievements", text);
    }

    private void showHistory() {
        ArrayList<String> records = game.getGameHistory().getRecords();

        String text = "";
        if (records.isEmpty()) {
            text = "Nothing here yet. Go and explore the campus!";
        }
        for (String record : records) {
            text = text + record + "\n";
        }
        showText("Quest History", text);
    }

    private void showText(String title, String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(new Font("Arial", Font.PLAIN, 14));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(520, 320));

        JOptionPane.showMessageDialog(this, scroll, title, JOptionPane.PLAIN_MESSAGE);
    }
}
