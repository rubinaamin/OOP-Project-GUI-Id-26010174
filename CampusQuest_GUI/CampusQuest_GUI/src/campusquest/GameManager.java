package campusquest;

import java.time.LocalDate;
import java.util.ArrayList;

// The "brain" of the game: scoring, hints, quests, unlocking and achievements.
// It does not read the keyboard. Main does that.
public class GameManager {

    public static final String FINAL_LOCATION = "Administration Building";
    public static final int HINT_COST = 5;

    private FileManager fileManager;
    private ArrayList<Quest> quests;
    private ArrayList<Challenge> challenges;
    private Leaderboard leaderboard;

    private Player player;
    private GameProgress progress;
    private ArrayList<CampusLocation> locations;
    private ArrayList<Achievement> achievements;
    private GameHistory history;
    private ArrayList<String> messages;   // news for the player (points, unlocks...)

    // Constructor 1: an existing player comes back.
    public GameManager(User user, FileManager fileManager) throws FileOperationException {
        this.fileManager = fileManager;
        this.player = fileManager.loadPlayer(user);
        setupGame();
    }

    // Constructor 2: a new player starts with the chosen character.
    public GameManager(User user, String character, FileManager fileManager)
            throws FileOperationException {
        this.fileManager = fileManager;
        this.player = fileManager.loadPlayer(user, character);
        setupGame();
    }

    private void setupGame() throws FileOperationException {
        String username = player.getUsername();

        quests = QuestionBank.createQuests();
        challenges = QuestionBank.createChallenges();
        leaderboard = new Leaderboard(fileManager);
        progress = fileManager.loadProgress(username);
        history = fileManager.loadHistory(username);
        messages = new ArrayList<String>();

        createLocations();
        createAchievements();

        // Re-unlock the achievements that were saved before.
        ArrayList<String> savedNames = fileManager.loadUnlockedAchievements(username);
        for (Achievement achievement : achievements) {
            if (savedNames.contains(achievement.getName())) {
                achievement.unlock();
            }
        }

        unlockLocations();
        messages.clear();
    }

    private void createLocations() {
        locations = new ArrayList<CampusLocation>();
        locations.add(new CampusLocation("Main Gate", "The main entrance of the campus.", 0));
        locations.add(new CampusLocation("Library", "Shelves full of books and quiet corners.", 40));
        locations.add(new CampusLocation("Computer Lab", "Rows of computers and blinking lights.", 80));
        locations.add(new CampusLocation("Cafeteria", "The smell of fresh food fills the air.", 120));
        locations.add(new CampusLocation("Auditorium", "A big hall for campus events.", 160));
        locations.add(new CampusLocation("Sports Ground", "A wide green field for sports.", 200));
        locations.add(new CampusLocation(FINAL_LOCATION, "The final destination of Campus Quest!", 240));
    }

    private void createAchievements() {
        achievements = new ArrayList<Achievement>();
        achievements.add(new Achievement("First Steps", "Solve your first challenge."));
        achievements.add(new Achievement("Quick Thinker", "Solve a timed challenge."));
        achievements.add(new Achievement("Quest Starter", "Complete your first quest."));
        achievements.add(new Achievement("Point Collector", "Reach 100 points."));
        achievements.add(new Achievement("Campus Explorer", "Unlock 4 locations."));
        achievements.add(new Achievement("Campus Champion", "Complete the final quest."));
    }

    // ======== Getters ========

    public Player getPlayer() {
        return player;
    }

    public GameProgress getProgress() {
        return progress;
    }

    public ArrayList<Quest> getQuests() {
        return quests;
    }

    public ArrayList<Challenge> getChallenges() {
        return challenges;
    }

    public Quest getQuestForLocation(String locationName) {
        for (Quest quest : quests) {
            if (quest.getLocationName().equals(locationName)) {
                return quest;
            }
        }
        return null;
    }

    public ArrayList<Challenge> getChallengesForLocation(String locationName) {
        ArrayList<Challenge> result = new ArrayList<Challenge>();
        for (Challenge challenge : challenges) {
            if (challenge.getLocationName().equals(locationName)) {
                result.add(challenge);
            }
        }
        return result;
    }

    public int countSolvedAt(String locationName) {
        int count = 0;
        for (Challenge challenge : getChallengesForLocation(locationName)) {
            if (progress.isChallengeSolved(challenge.getId())) {
                count++;
            }
        }
        return count;
    }

    public boolean allChallengesSolved(String locationName) {
        return countSolvedAt(locationName) == getChallengesForLocation(locationName).size();
    }

    public Leaderboard getLeaderboard() {
        return leaderboard;
    }

    public ArrayList<CampusLocation> getLocations() {
        return locations;
    }

    public ArrayList<Achievement> getAchievements() {
        return achievements;
    }

    public GameHistory getGameHistory() {
        return history;
    }

    // Give the waiting messages to the screen, then empty the list.
    public ArrayList<String> takeMessages() {
        ArrayList<String> copy = new ArrayList<String>(messages);
        messages.clear();
        return copy;
    }

    // ======== Locations ========

    // Position 0 is the first location. Throws an exception if it is locked.
    public CampusLocation getLocation(int index) throws LocationUnavailableException {
        if (index < 0 || index >= locations.size()) {
            throw new LocationUnavailableException("That location does not exist.");
        }

        CampusLocation location = locations.get(index);
        if (!progress.isLocationUnlocked(location.getName())) {
            throw new LocationUnavailableException(location.getName()
                    + " is locked. You need " + location.getRequiredPoints() + " points.");
        }

        return location;
    }

         // Points earned from solved challenges and completed quests.
    // Hints lower the score but are NOT subtracted here, so a player can never get stuck.
    private int getEarnedPoints() {
        int total = 0;
        for (Challenge challenge : challenges) {
            if (progress.isChallengeSolved(challenge.getId())) {
                total = total + challenge.getPoints();
            }
        }
        for (Quest quest : quests) {
            if (progress.isQuestCompleted(quest.getTitle())) {
                total = total + quest.getRewardPoints();
            }
        }
        return total;
    }

    // Unlock every location the player has earned enough points for.
    private void unlockLocations() {
        for (CampusLocation location : locations) {
            if (getEarnedPoints() >= location.getRequiredPoints()
                    && !progress.isLocationUnlocked(location.getName())) {
                progress.unlockLocation(location.getName());
                messages.add("New location unlocked: " + location.getName() + "!");
                addHistory("Unlocked location: " + location.getName());
            }
        }
    }

    // ======== Hints and answers ========

    public boolean canAffordHint() {
        return player.getScore() >= HINT_COST;
    }

    public String useHint(Challenge challenge) {
        player.deductScore(HINT_COST);
        progress.addHint();
        addHistory("Used a hint on " + challenge.getChallengeType()
                + " #" + challenge.getId() + " (-" + HINT_COST + " points)");
        return challenge.getHint();
    }

    // Returns true if the answer is correct.
        public boolean submitAnswer(Challenge challenge, String answer) throws InvalidInputException {
        if (progress.isChallengeSolved(challenge.getId())) {
            throw new InvalidInputException("You already solved this challenge.");
        }

        boolean correct = challenge.checkAnswer(answer);
        if (!correct) {
            return false;
        }

        int points = challenge.calculateScore();
        player.addScore(points);
        progress.addSolvedChallenge(challenge.getId());
        if (challenge.getTimeLimit() > 0) {
            progress.addTimedSolved();
        }

        messages.add("Correct! You earned " + points + " points.");
        addHistory("Solved " + challenge.getChallengeType() + " #" + challenge.getId()
                + " (+" + points + " points)");

        checkQuest(challenge.getLocationName());
        unlockLocations();
        checkAchievements();
        return true;
    }

    // ======== Quests ========

    // The quest of a location is finished when all its challenges are solved.
    private void checkQuest(String locationName) {
        Quest quest = getQuestForLocation(locationName);
        if (quest == null || progress.isQuestCompleted(quest.getTitle())) {
            return;
        }

        if (allChallengesSolved(locationName)) {
            progress.addCompletedQuest(quest.getTitle());
            player.addScore(quest.getRewardPoints());
            messages.add("QUEST COMPLETE: " + quest.getTitle()
                    + " (+" + quest.getRewardPoints() + " points)");
            addHistory("Completed quest: " + quest.getTitle()
                    + " (+" + quest.getRewardPoints() + " points)");

            if (locationName.equals(FINAL_LOCATION)) {
                progress.setGameCompleted(true);
                messages.add("CONGRATULATIONS! You finished Campus Quest!");
            }
        }
    }

    // ======== Achievements ========

    private void checkAchievements() {
        for (Achievement achievement : achievements) {
            if (achievement.isUnlocked()) {
                continue;
            }

            String name = achievement.getName();
            boolean earned = false;

            if (name.equals("First Steps")) {
                earned = progress.getSolvedCount() >= 1;
            } else if (name.equals("Quick Thinker")) {
                earned = progress.getTimedSolved() >= 1;
            } else if (name.equals("Quest Starter")) {
                earned = progress.getCompletedQuests().size() >= 1;
            } else if (name.equals("Point Collector")) {
                earned = player.getScore() >= 100;
            } else if (name.equals("Campus Explorer")) {
                earned = progress.getUnlockedLocations().size() >= 4;
            } else if (name.equals("Campus Champion")) {
                earned = progress.isGameCompleted();
            }

            if (earned) {
                achievement.unlock();
                messages.add("Achievement unlocked: " + name + "!");
                addHistory("Achievement unlocked: " + name);
            }
        }
    }

    // ======== History and saving ========

    private void addHistory(String text) {
        history.addRecord(LocalDate.now() + " - " + text);
    }

    public void saveGame() throws FileOperationException {
        String username = player.getUsername();
        fileManager.savePlayer(player);
        fileManager.saveProgress(username, progress);
        fileManager.saveHistory(username, history);
        fileManager.saveAchievements(username, achievements);
        leaderboard.updatePlayer(player);
    }
}
