package campusquest;

// Every challenge must be able to do these things.
public interface Challengeable {

    void startChallenge();

    void displayChallenge();

    String getDisplayText();

    boolean checkAnswer(String answer) throws InvalidInputException;

    int calculateScore();

    String getHint();
}
