package campusquest;

public class RiddleChallenge extends Challenge {

    public RiddleChallenge(int id, String locationName, String question,
                           String answer, int points, String hint) {
        super(id, locationName, question, answer, points, hint);
    }

    @Override
    public String getChallengeType() {
        return "Riddle";
    }

    // Overriding: "a clock", "the clock" and "clock" are all accepted.
    @Override
    public boolean checkAnswer(String userAnswer) throws InvalidInputException {
        String cleaned = "";
        if (userAnswer != null) {
            cleaned = userAnswer.trim().toLowerCase();
        }

        if (cleaned.startsWith("a ")) {
            cleaned = cleaned.substring(2);
        } else if (cleaned.startsWith("an ")) {
            cleaned = cleaned.substring(3);
        } else if (cleaned.startsWith("the ")) {
            cleaned = cleaned.substring(4);
        }

        return super.checkAnswer(cleaned);
    }
}
