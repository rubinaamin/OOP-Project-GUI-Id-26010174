package campusquest;

// Abstract parent class of all challenges.
// Child classes: RiddleChallenge, QuizChallenge, PuzzleChallenge, MemoryChallenge.
public abstract class Challenge implements Challengeable {

    private int id;
    private String locationName;
    private String question;
    private String answer;
    private int points;
    private String hint;
    private int timeLimit;   // in seconds. 0 means "no time limit".
    private long startTime;  // the moment the challenge started

    // Constructor 1: challenge without a time limit.
    public Challenge(int id, String locationName, String question,
                     String answer, int points, String hint) {
        this(id, locationName, question, answer, points, hint, 0);
    }

    // Constructor 2: challenge with a time limit.
    public Challenge(int id, String locationName, String question,
                     String answer, int points, String hint, int timeLimit) {
        this.id = id;
        this.locationName = locationName;
        this.question = question;
        this.answer = answer;
        this.points = points;
        this.hint = hint;
        this.timeLimit = timeLimit;
        this.startTime = 0;
    }

    // Each child class gives its own type name.
    public abstract String getChallengeType();

    public int getId() {
        return id;
    }

    public String getLocationName() {
        return locationName;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }

    public int getPoints() {
        return points;
    }

    public int getTimeLimit() {
        return timeLimit;
    }

    @Override
    public String getHint() {
        return hint;
    }

    // Console version: show the challenge, then start the clock.
    @Override
    public void startChallenge() {
        displayChallenge();
        startTimer();
    }
        // Overloaded method: the same, but it also greets the player by name.
    public void startChallenge(String playerName) {
        System.out.println("Good luck, " + playerName + "!");
        startChallenge();
    }

    // Starts the clock. (The GUI calls this directly.)
    public void startTimer() {
        startTime = System.currentTimeMillis();
    }

    // The text of the challenge. The GUI shows it in a window.
    @Override
    public String getDisplayText() {
        String text = "[" + getChallengeType() + " - " + points + " points]\n" + question;
        if (timeLimit > 0) {
            text = text + "\nTime limit: " + timeLimit + " seconds!";
        }
        return text;
    }

    // The console version prints the same text.
    @Override
    public void displayChallenge() {
        System.out.println(getDisplayText());
    }

    // Only memory challenges show something first and then hide it.
    // (Child classes can override these two methods.)
    public int getPreviewSeconds() {
        return 0;
    }

    public String getPreviewText() {
        return "";
    }

    @Override
    public boolean checkAnswer(String userAnswer) throws InvalidInputException {
        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            throw new InvalidInputException("Answer cannot be empty.");
        }
        return userAnswer.trim().equalsIgnoreCase(answer);
    }

    @Override
    public int calculateScore() {
        return points;
    }

    public int getSecondsTaken() {
        long milliseconds = System.currentTimeMillis() - startTime;
        return (int) (milliseconds / 1000);
    }

    public boolean isTimeUp() {
        return timeLimit > 0 && getSecondsTaken() > timeLimit;
    }
}
