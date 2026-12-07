/**
 * USER-DEFINED EXCEPTION: thrown whenever a registration (or related)
 * operation breaks an academic rule. It is a checked exception, so the
 * caller is forced to handle it.
 */
public class RegistrationException extends Exception {

    private static final long serialVersionUID = 1L;

    public RegistrationException(String message) {
        super(message);
    }
}
