/**
 * Exception thrown when a player attempts to make an illegal move.
 */
public class InvalidMoveException extends Exception {

    /**
     * Creates a new instance with the provided message.
     *
     * @param message reason the move is invalid
     */
    public InvalidMoveException(String message) {
        super(message);
    }
}
