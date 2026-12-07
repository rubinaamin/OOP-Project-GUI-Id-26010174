package campusquest;

import java.util.ArrayList;

// Keeps the ranking of all players by score.
public class Leaderboard {

    private FileManager fileManager;
    private ArrayList<LeaderboardEntry> entries;

    public Leaderboard(FileManager fileManager) throws FileOperationException {
        this.fileManager = fileManager;
        this.entries = fileManager.loadLeaderboard();
        sortEntries();
    }

    // Add the player, or update the player's line if it already exists.
    public void updatePlayer(Player player) throws FileOperationException {
        boolean found = false;

        for (LeaderboardEntry entry : entries) {
            if (entry.getUsername().equalsIgnoreCase(player.getUsername())) {
                entry.update(player.getCharacter(), player.getScore(), player.getLevel());
                found = true;
            }
        }

        if (!found) {
            entries.add(new LeaderboardEntry(player.getUsername(), player.getCharacter(),
                    player.getScore(), player.getLevel()));
        }

        sortEntries();
        fileManager.saveLeaderboard(entries);
    }

    // The best "count" players.
    public ArrayList<LeaderboardEntry> getTopPlayers(int count) {
        ArrayList<LeaderboardEntry> top = new ArrayList<LeaderboardEntry>();
        for (int i = 0; i < entries.size() && i < count; i++) {
            top.add(entries.get(i));
        }
        return top;
    }

    // Rank 1 is the best player. Returns 0 if the player is not found.
    public int getRank(String username) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).getUsername().equalsIgnoreCase(username)) {
                return i + 1;
            }
        }
        return 0;
    }

    // Sort from the highest score to the lowest score.
    private void sortEntries() {
        for (int i = 0; i < entries.size(); i++) {
            for (int j = i + 1; j < entries.size(); j++) {
                if (entries.get(i).getScore() < entries.get(j).getScore()) {
                    LeaderboardEntry temp = entries.get(i);
                    entries.set(i, entries.get(j));
                    entries.set(j, temp);
                }
            }
        }
    }
}
