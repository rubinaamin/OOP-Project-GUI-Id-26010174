package campusquest;

// A Player is a User who also has a character, a score and a level.
public class Player extends User implements Scoreable {

    public static final String[] CHARACTERS = {"Explorer", "Scholar", "Athlete", "Artist"};

    private String character;
    private int score;
    private int level;

    // Constructor 1: uses the default character.
    public Player(String username, String email) {
        this(username, email, "Explorer");
    }

    // Constructor 2: the player picks a character.
    public Player(String username, String email, String character) {
        super(username, email);
        this.character = character;
        this.score = 0;
        this.level = 1;
    }

    public String getCharacter() {
        return character;
    }

    public int getLevel() {
        return level;
    }

    @Override
    public int getScore() {
        return score;
    }

    @Override
    public void addScore(int points) {
        if (points > 0) {
            score = score + points;
            updateLevel();
        }
    }

    @Override
    public void deductScore(int points) {
        if (points > 0) {
            score = score - points;
            if (score < 0) {
                score = 0;
            }
            updateLevel();
        }
    }

    // Used when loading a saved player from a file.
    public void setScore(int score) {
        if (score >= 0) {
            this.score = score;
            updateLevel();
        }
    }

    // Overloaded method 1: change only the character.
    public void updateProfile(String newCharacter) {
        if (newCharacter != null && !newCharacter.trim().isEmpty()) {
            character = newCharacter.trim();
        }
    }

    // Overloaded method 2: change the character and the email.
    public void updateProfile(String newCharacter, String newEmail) {
        updateProfile(newCharacter);
        setEmail(newEmail);
    }

    // Overrides User.getInfo() to show more details.
    @Override
    public String getInfo() {
        return "Player: " + getUsername() + " (" + getEmail() + ")"
                + "\nCharacter: " + character
                + "\nScore: " + score
                + "\nLevel: " + level;
    }

    // Every 100 points is one level.
    private void updateLevel() {
        level = score / 100 + 1;
    }
}
