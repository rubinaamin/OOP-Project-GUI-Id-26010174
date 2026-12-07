package campusquest;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

// The only class that reads and writes files.
// Every record is one line of text. The parts are separated by ";".
public class FileManager implements Persistable {

    private static final String FOLDER = "data/";

    public FileManager() {
        File folder = new File("data");
        folder.mkdirs();
    }

    // Each player has their own files, for example: data/aunamika_progress.txt
    private String getFileName(String username, String type) {
        return FOLDER + username.toLowerCase() + "_" + type + ".txt";
    }

    // ======== Basic reading and writing (all other methods use these two) ========

    public ArrayList<String> readLines(String fileName) throws FileOperationException {
        ArrayList<String> lines = new ArrayList<String>();
        File file = new File(fileName);

        if (!file.exists()) {
            return lines;   // no file yet means no data yet
        }

        try {
            Scanner reader = new Scanner(file);
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
            reader.close();
        } catch (FileNotFoundException e) {
            throw new FileOperationException("Could not read the file: " + fileName);
        }

        return lines;
    }

    public void writeLines(String fileName, ArrayList<String> lines, boolean append)
            throws FileOperationException {
        try {
            FileWriter writer = new FileWriter(fileName, append);
            for (String line : lines) {
                writer.write(line + "\n");
            }
            writer.close();
        } catch (IOException e) {
            throw new FileOperationException("Could not write the file: " + fileName);
        }
    }

    // ======== Accounts (used by AuthManager) ========

    public ArrayList<String> loadAccounts() throws FileOperationException {
        return readLines(FOLDER + "accounts.txt");
    }

    public void saveAccount(String accountLine) throws FileOperationException {
        ArrayList<String> lines = new ArrayList<String>();
        lines.add(accountLine);
        writeLines(FOLDER + "accounts.txt", lines, true);
    }

    public void saveAllAccounts(ArrayList<String> accountLines) throws FileOperationException {
        writeLines(FOLDER + "accounts.txt", accountLines, false);
    }

    // ======== Player profile ========

    public boolean profileExists(String username) {
        File file = new File(getFileName(username, "profile"));
        return file.exists();
    }

    @Override
    public void savePlayer(Player player) throws FileOperationException {
        ArrayList<String> lines = new ArrayList<String>();
        lines.add(player.getUsername() + ";" + player.getCharacter() + ";"
                + player.getScore() + ";" + player.getLevel());
        writeLines(getFileName(player.getUsername(), "profile"), lines, false);
    }

    // Overloaded method 1: load a saved player (or a new default player).
    @Override
    public Player loadPlayer(User user) throws FileOperationException {
        return loadPlayer(user, "Explorer");
    }

    // Overloaded method 2: if there is no saved player, create one with this character.
    @Override
    public Player loadPlayer(User user, String defaultCharacter) throws FileOperationException {
        ArrayList<String> lines = readLines(getFileName(user.getUsername(), "profile"));

        if (lines.isEmpty()) {
            return new Player(user.getUsername(), user.getEmail(), defaultCharacter);
        }

        String[] parts = lines.get(0).split(";");
        if (parts.length != 4) {
            throw new FileOperationException("The profile file is damaged.");
        }

        try {
            Player player = new Player(user.getUsername(), user.getEmail(), parts[1]);
            player.setScore(Integer.parseInt(parts[2]));
            return player;
        } catch (NumberFormatException e) {
            throw new FileOperationException("The profile file is damaged.");
        }
    }

    // ======== Game progress ========

    @Override
    public void saveProgress(String username, GameProgress progress) throws FileOperationException {
        ArrayList<String> lines = new ArrayList<String>();
        lines.add("HINTS;" + progress.getHintsUsed());
        lines.add("TIMED;" + progress.getTimedSolved());
        lines.add("DONE;" + progress.isGameCompleted());

        for (int id : progress.getSolvedChallenges()) {
            lines.add("SOLVED;" + id);
        }
        for (String quest : progress.getCompletedQuests()) {
            lines.add("QUEST;" + quest);
        }
        for (String location : progress.getUnlockedLocations()) {
            lines.add("UNLOCK;" + location);
        }

        writeLines(getFileName(username, "progress"), lines, false);
    }

    @Override
    public GameProgress loadProgress(String username) throws FileOperationException {
        GameProgress progress = new GameProgress();
        ArrayList<String> lines = readLines(getFileName(username, "progress"));

        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length < 2) {
                continue;
            }

            String type = parts[0];
            String value = parts[1];

            try {
                if (type.equals("HINTS")) {
                    progress.setHintsUsed(Integer.parseInt(value));
                } else if (type.equals("TIMED")) {
                    progress.setTimedSolved(Integer.parseInt(value));
                } else if (type.equals("DONE")) {
                    progress.setGameCompleted(Boolean.parseBoolean(value));
                } else if (type.equals("SOLVED")) {
                    progress.addSolvedChallenge(Integer.parseInt(value));
                } else if (type.equals("QUEST")) {
                    progress.addCompletedQuest(value);
                } else if (type.equals("UNLOCK")) {
                    progress.unlockLocation(value);
                }
            } catch (NumberFormatException e) {
                throw new FileOperationException("The progress file is damaged.");
            }
        }

        return progress;
    }

    // ======== Quest history ========

    @Override
    public void saveHistory(String username, GameHistory history) throws FileOperationException {
        writeLines(getFileName(username, "history"), history.getRecords(), false);
    }

    @Override
    public GameHistory loadHistory(String username) throws FileOperationException {
        GameHistory history = new GameHistory();
        for (String line : readLines(getFileName(username, "history"))) {
            history.addRecord(line);
        }
        return history;
    }

    // ======== Achievements (only the unlocked names are saved) ========

    @Override
    public void saveAchievements(String username, ArrayList<Achievement> achievements)
            throws FileOperationException {
        ArrayList<String> lines = new ArrayList<String>();
        for (Achievement achievement : achievements) {
            if (achievement.isUnlocked()) {
                lines.add(achievement.getName());
            }
        }
        writeLines(getFileName(username, "achievements"), lines, false);
    }

    @Override
    public ArrayList<String> loadUnlockedAchievements(String username) throws FileOperationException {
        return readLines(getFileName(username, "achievements"));
    }

    // ======== Leaderboard ========

    @Override
    public void saveLeaderboard(ArrayList<LeaderboardEntry> entries) throws FileOperationException {
        ArrayList<String> lines = new ArrayList<String>();
        for (LeaderboardEntry entry : entries) {
            lines.add(entry.getUsername() + ";" + entry.getCharacter() + ";"
                    + entry.getScore() + ";" + entry.getLevel());
        }
        writeLines(FOLDER + "leaderboard.txt", lines, false);
    }

    @Override
    public ArrayList<LeaderboardEntry> loadLeaderboard() throws FileOperationException {
        ArrayList<LeaderboardEntry> entries = new ArrayList<LeaderboardEntry>();
        ArrayList<String> lines = readLines(FOLDER + "leaderboard.txt");

        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length != 4) {
                continue;
            }
            try {
                int score = Integer.parseInt(parts[2]);
                int level = Integer.parseInt(parts[3]);
                entries.add(new LeaderboardEntry(parts[0], parts[1], score, level));
            } catch (NumberFormatException e) {
                // skip a damaged line
            }
        }

        return entries;
    }
}
