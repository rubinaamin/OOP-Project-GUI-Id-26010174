package campusquest;

import javax.swing.UIManager;

// Starts the GUI version of Campus Quest.
// (The text version is in ConsoleMain.java.)
public class Main {

    public static void main(String[] args) {
        // Use the normal look of the computer (Windows, Mac...).
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // If it does not work, Java uses its default look. That is fine.
        }

        FileManager fileManager = new FileManager();
        AuthManager auth = new AuthManager(fileManager);

        new LoginFrame(fileManager, auth);
    }
}
