package campusquest;

import java.util.ArrayList;

// Save and load operations for the game data.
public interface Persistable {

    void savePlayer(Player player) throws FileOperationException;

    Player loadPlayer(User user) throws FileOperationException;

    Player loadPlayer(User user, String defaultCharacter) throws FileOperationException;

    void saveProgress(String username, GameProgress progress) throws FileOperationException;

    GameProgress loadProgress(String username) throws FileOperationException;

    void saveHistory(String username, GameHistory history) throws FileOperationException;

    GameHistory loadHistory(String username) throws FileOperationException;

    void saveAchievements(String username, ArrayList<Achievement> achievements) throws FileOperationException;

    ArrayList<String> loadUnlockedAchievements(String username) throws FileOperationException;

    void saveLeaderboard(ArrayList<LeaderboardEntry> entries) throws FileOperationException;

    ArrayList<LeaderboardEntry> loadLeaderboard() throws FileOperationException;
}
