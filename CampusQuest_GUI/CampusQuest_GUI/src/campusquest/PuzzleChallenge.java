package campusquest;

// Number puzzles, word puzzles and logic puzzles. Puzzles are timed.
public class PuzzleChallenge extends Challenge {

    public PuzzleChallenge(int id, String locationName, String question,
                           String answer, int points, String hint, int timeLimit) {
        super(id, locationName, question, answer, points, hint, timeLimit);
    }

    @Override
    public String getChallengeType() {
        return "Puzzle";
    }

    // Overriding: 5 bonus points for answering in half of the time limit.
    @Override
    public int calculateScore() {
        int score = getPoints();
        if (getSecondsTaken() <= getTimeLimit() / 2) {
            score = score + 5;
        }
        return score;
    }
}
