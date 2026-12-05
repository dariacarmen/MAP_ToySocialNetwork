package socialnetwork.domain.validators;

import socialnetwork.domain.CererePrietenie;
/**
 * Concrete validation strategy for {@link CererePrietenie}.
 * <p>
 * A request is valid if the sender, the receiver, the status and the date
 * exist and the sender is not the receiver. The id may be missing (a new
 * request receives its id from the storage).
 */
public class CererePrietenieValidator implements Validator<CererePrietenie> {

    /**
     * Creates a validator for friend requests.
     */
    public CererePrietenieValidator() {
    }
    /**
     * Validates a friend request.
     * @param c the request to validate
     * @throws ValidationException if the request is not valid; the message contains all the errors found
     */
    @Override
    public void validate(CererePrietenie c) {
        String errors = "";
        if (c.getFrom() == null || c.getTo() == null) {
            errors += "Expeditorul si destinatarul trebuie sa existe. ";
        } else if (c.getFrom().equals(c.getTo())) {
            errors += "Nu poti trimite o cerere de prietenie catre tine. ";
        }
        if (c.getStatus() == null) {
            errors += "Statusul trebuie sa existe. ";
        }
        if (c.getDate() == null) {
            errors += "Data trebuie sa existe. ";
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors.trim());
        }
    }
}