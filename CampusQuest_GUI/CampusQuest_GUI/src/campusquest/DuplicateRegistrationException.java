package campusquest;

// A duplicate registration is a special kind of invalid login data.
public class DuplicateRegistrationException extends InvalidLoginException {

    public DuplicateRegistrationException(String message) {
        super(message);
    }
}
