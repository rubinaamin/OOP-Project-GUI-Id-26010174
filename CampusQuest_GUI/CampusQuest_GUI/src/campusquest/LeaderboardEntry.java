package campusquest;

// One line of the leaderboard.
public class LeaderboardEntry {

    private String username;
    private String character;
    private int score;
    private int level;

    public LeaderboardEntry(String username, String character, int score, int level) {
        this.username = username;
        this.character = character;
        this.score = score;
        this.level = level;
    }

    public String getUsername() {
        return username;
    }

    public String getCharacter() {
        return character;
    }

    public int getScore() {
        return score;
    }

    public int getLevel() {
        return level;
    }

    public void update(String character, int score, int level) {
        this.character = character;
        this.score = score;
        this.level = level;
    }
}
