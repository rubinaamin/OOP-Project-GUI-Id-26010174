package campusquest;

// The sequence is shown for a few seconds, then hidden. The player types it back.
public class MemoryChallenge extends Challenge {

    private int showSeconds;

    public MemoryChallenge(int id, String locationName, String question,
                           String sequence, int points, String hint, int showSeconds) {
        super(id, locationName, question, sequence, points, hint);
        this.showSeconds = showSeconds;
    }

    @Override
    public String getChallengeType() {
        return "Memory";
    }

    // Overriding: the GUI shows the sequence for this many seconds, then hides it.
    @Override
    public int getPreviewSeconds() {
        return showSeconds;
    }

    @Override
    public String getPreviewText() {
        return "Memorize this: " + getAnswer();
    }

    // Overriding (console version): show the sequence, wait, then push it off the screen.
    @Override
    public void displayChallenge() {
        super.displayChallenge();
        System.out.println("Memorize this: " + getAnswer());
        System.out.println("(It will disappear in " + showSeconds + " seconds)");

        try {
            Thread.sleep(showSeconds * 1000);
        } catch (InterruptedException e) {
            System.out.println("Waiting was interrupted.");
        }

        for (int i = 0; i < 40; i++) {
            System.out.println();
        }
        System.out.println("The sequence is hidden. Type it back from memory!");
    }

    // Overriding: spaces do not matter ("7391" and "7 3 9 1" are both fine).
    @Override
    public boolean checkAnswer(String userAnswer) throws InvalidInputException {
        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            throw new InvalidInputException("Answer cannot be empty.");
        }

        String typed = userAnswer.replace(" ", "");
        String correct = getAnswer().replace(" ", "");
        return typed.equals(correct);
    }
}
