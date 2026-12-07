package campusquest;

import java.util.ArrayList;

public class GameHistory {

    private ArrayList<String> history;

    public GameHistory() {
        history = new ArrayList<String>();
    }

    public void addRecord(String record) {
        if (record != null && !record.trim().isEmpty()) {
            history.add(record);
        }
    }

    public ArrayList<String> getRecords() {
        return new ArrayList<String>(history);
    }

    public void showHistory() {
        System.out.println("\n===== GAME HISTORY =====");

        if (history.isEmpty()) {
            System.out.println("No game history available.");
        } else {
            for (String record : history) {
                System.out.println(record);
            }
        }
    }
}
