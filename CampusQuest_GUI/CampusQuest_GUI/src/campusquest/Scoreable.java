package campusquest;

// Anything that has a score (for example, a Player).
public interface Scoreable {

    int getScore();

    void addScore(int points);

    void deductScore(int points);
}
