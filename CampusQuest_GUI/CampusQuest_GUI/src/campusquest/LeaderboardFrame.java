package campusquest;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.ArrayList;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

// Shows the top 10 players in a table.
public class LeaderboardFrame extends JFrame {

    public LeaderboardFrame(GameManager game, CampusFrame campus) {
        setTitle("Leaderboard");
        setSize(500, 380);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(campus);
        setLayout(new BorderLayout(10, 10));

        ArrayList<LeaderboardEntry> top = game.getLeaderboard().getTopPlayers(10);

        // The table: column names and one row for each player.
        String[] columns = {"Rank", "Player", "Character", "Score", "Level"};
        String[][] rows = new String[top.size()][5];
        for (int i = 0; i < top.size(); i++) {
            LeaderboardEntry entry = top.get(i);
            rows[i][0] = String.valueOf(i + 1);
            rows[i][1] = entry.getUsername();
            rows[i][2] = entry.getCharacter();
            rows[i][3] = String.valueOf(entry.getScore());
            rows[i][4] = String.valueOf(entry.getLevel());
        }

        JTable table = new JTable(rows, columns);
        table.setRowHeight(26);
        table.setFont(new Font("Arial", Font.PLAIN, 15));
        table.setEnabled(false);   // the player cannot edit the table
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom: the rank of the current player
        int rank = game.getLeaderboard().getRank(game.getPlayer().getUsername());
        JLabel yourRank = new JLabel("Your rank: #" + rank, JLabel.CENTER);
        yourRank.setFont(new Font("Arial", Font.BOLD, 16));
        add(yourRank, BorderLayout.SOUTH);

        setVisible(true);
    }
}
