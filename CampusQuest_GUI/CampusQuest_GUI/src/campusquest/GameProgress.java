package campusquest;

import java.util.ArrayList;

// Remembers what one player has already done.
public class GameProgress {

    private ArrayList<Integer> solvedChallenges;
    private ArrayList<String> completedQuests;
    private ArrayList<String> unlockedLocations;
    private int hintsUsed;
    private int timedSolved;
    private boolean gameCompleted;

    public GameProgress() {
        solvedChallenges = new ArrayList<Integer>();
        completedQuests = new ArrayList<String>();
        unlockedLocations = new ArrayList<String>();
        hintsUsed = 0;
        timedSolved = 0;
        gameCompleted = false;
    }

    // ----- challenges -----
    public void addSolvedChallenge(int id) {
        if (!isChallengeSolved(id)) {
            solvedChallenges.add(id);
        }
    }

    public boolean isChallengeSolved(int id) {
        return solvedChallenges.contains(id);
    }

    public ArrayList<Integer> getSolvedChallenges() {
        return solvedChallenges;
    }

    public int getSolvedCount() {
        return solvedChallenges.size();
    }

    // ----- quests -----
    public void addCompletedQuest(String title) {
        if (!isQuestCompleted(title)) {
            completedQuests.add(title);
        }
    }

    public boolean isQuestCompleted(String title) {
        return completedQuests.contains(title);
    }

    public ArrayList<String> getCompletedQuests() {
        return completedQuests;
    }

    // ----- locations -----
    public void unlockLocation(String name) {
        if (!isLocationUnlocked(name)) {
            unlockedLocations.add(name);
        }
    }

    public boolean isLocationUnlocked(String name) {
        return unlockedLocations.contains(name);
    }

    public ArrayList<String> getUnlockedLocations() {
        return unlockedLocations;
    }

    // ----- counters and flags -----
    public int getHintsUsed() {
        return hintsUsed;
    }

    public void setHintsUsed(int hintsUsed) {
        this.hintsUsed = hintsUsed;
    }

    public void addHint() {
        hintsUsed++;
    }

    public int getTimedSolved() {
        return timedSolved;
    }

    public void setTimedSolved(int timedSolved) {
        this.timedSolved = timedSolved;
    }

    public void addTimedSolved() {
        timedSolved++;
    }

    public boolean isGameCompleted() {
        return gameCompleted;
    }

    public void setGameCompleted(boolean gameCompleted) {
        this.gameCompleted = gameCompleted;
    }
}
