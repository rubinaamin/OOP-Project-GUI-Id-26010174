package campusquest;

import java.util.ArrayList;

// Handles registration, login and the current session.
// accounts.txt line format:  username;email;passwordCode
public class AuthManager {

    private FileManager fileManager;
    private User currentUser;   // the player who is logged in now (the session)

    public AuthManager(FileManager fileManager) {
        this.fileManager = fileManager;
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }

    public void register(String username, String email, String password)
            throws InvalidLoginException, FileOperationException {

        username = username.trim();
        email = email.trim();

        if (!isValidUsername(username)) {
            throw new InvalidLoginException(
                    "Username must be 3-15 characters (letters, numbers or _).");
        }
        if (!isValidEmail(email)) {
            throw new InvalidLoginException("Please enter a valid email.");
        }
        if (!isValidPassword(password)) {
            throw new InvalidLoginException("Password must have at least 8 characters, "
                    + "one uppercase letter, one lowercase letter, one number "
                    + "and one special character.");
        }

        ArrayList<String> accounts = fileManager.loadAccounts();
        for (String line : accounts) {
            String[] parts = line.split(";");
            if (parts.length != 3) {
                continue;
            }
            if (parts[0].equalsIgnoreCase(username)) {
                throw new DuplicateRegistrationException("That username is already taken.");
            }
            if (parts[1].equalsIgnoreCase(email)) {
                throw new DuplicateRegistrationException("That email is already registered.");
            }
        }

        fileManager.saveAccount(username + ";" + email + ";" + makeCode(password));
    }

    // Returns the User if the username and password are correct.
    public User login(String username, String password)
            throws InvalidLoginException, FileOperationException {

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            throw new InvalidLoginException("Username and password are required.");
        }

        ArrayList<String> accounts = fileManager.loadAccounts();
        for (String line : accounts) {
            String[] parts = line.split(";");
            if (parts.length != 3) {
                continue;
            }
            if (parts[0].equalsIgnoreCase(username.trim())
                    && parts[2].equals(makeCode(password))) {
                currentUser = new User(parts[0], parts[1]);
                return currentUser;
            }
        }

        throw new InvalidLoginException("Incorrect username or password.");
    }

    // Change the email of a registered player.
    public void updateEmail(String username, String newEmail)
            throws InvalidLoginException, FileOperationException {

        newEmail = newEmail.trim();
        if (!isValidEmail(newEmail)) {
            throw new InvalidLoginException("Please enter a valid email.");
        }

        ArrayList<String> accounts = fileManager.loadAccounts();
        ArrayList<String> updated = new ArrayList<String>();

        for (String line : accounts) {
            String[] parts = line.split(";");
            if (parts.length != 3) {
                updated.add(line);
                continue;
            }
            if (!parts[0].equalsIgnoreCase(username) && parts[1].equalsIgnoreCase(newEmail)) {
                throw new DuplicateRegistrationException("That email is already registered.");
            }
            if (parts[0].equalsIgnoreCase(username)) {
                updated.add(parts[0] + ";" + newEmail + ";" + parts[2]);
            } else {
                updated.add(line);
            }
        }

        fileManager.saveAllAccounts(updated);

        if (currentUser != null) {
            currentUser.setEmail(newEmail);
        }
    }

    // 3 to 15 characters: only letters, numbers and underscore.
    public boolean isValidUsername(String username) {
        if (username == null || username.length() < 3 || username.length() > 15) {
            return false;
        }
        for (int i = 0; i < username.length(); i++) {
            char ch = username.charAt(i);
            if (!Character.isLetterOrDigit(ch) && ch != '_') {
                return false;
            }
        }
        return true;
    }

    // Simple check: has an @, a dot after the @, and no spaces or ";".
    public boolean isValidEmail(String email) {
        if (email == null || email.contains(" ") || email.contains(";")) {
            return false;
        }
        int at = email.indexOf('@');
        int dot = email.lastIndexOf('.');
        return at > 0 && dot > at + 1 && dot < email.length() - 1;
    }

    // At least 8 characters with uppercase, lowercase, number and special character.
    public boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean upper = false;
        boolean lower = false;
        boolean number = false;
        boolean special = false;

        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isUpperCase(ch)) {
                upper = true;
            } else if (Character.isLowerCase(ch)) {
                lower = true;
            } else if (Character.isDigit(ch)) {
                number = true;
            } else if (ch != ';' && ch != ' ') {
                special = true;
            }
        }

        return upper && lower && number && special;
    }

    // The password is never saved as plain text. We save a number made from it.
    // (A real application would use a stronger method such as SHA-256.)
    private String makeCode(String password) {
        return String.valueOf(password.hashCode());
    }
}
