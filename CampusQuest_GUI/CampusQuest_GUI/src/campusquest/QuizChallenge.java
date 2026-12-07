package campusquest;

// A multiple-choice question (MCQ). The answer is the letter A, B, C or D.
public class QuizChallenge extends Challenge {

    private String[] options;

    public QuizChallenge(int id, String locationName, String question,
                         String[] options, String answer, int points, String hint) {
        super(id, locationName, question, answer, points, hint);
        this.options = options;
    }

    @Override
    public String getChallengeType() {
        return "Quiz";
    }

    // Overriding: the question text plus the four options.
    @Override
    public String getDisplayText() {
        String text = super.getDisplayText();
        String[] letters = {"A", "B", "C", "D"};
        for (int i = 0; i < options.length; i++) {
            text = text + "\n   " + letters[i] + ") " + options[i];
        }
        return text;
    }

    // Overriding: only A, B, C or D is a valid answer.
    @Override
    public boolean checkAnswer(String userAnswer) throws InvalidInputException {
        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            throw new InvalidInputException("Answer cannot be empty.");
        }

        String letter = userAnswer.trim().toUpperCase();
        if (!letter.equals("A") && !letter.equals("B")
                && !letter.equals("C") && !letter.equals("D")) {
            throw new InvalidInputException("Please answer with A, B, C or D.");
        }

        return letter.equals(getAnswer());
    }
}
