package exceptions;

/**
 * Thrown when a player attempts to move or flip a boxes.FixedBox.
 * FixedBoxes cannot be rolled or flipped.
 */
public class UnmovableFixedBoxException extends Exception {

    public UnmovableFixedBoxException() {
        super("ERROR: This box is FIXED and cannot be moved or flipped!");
    }

    public UnmovableFixedBoxException(String message) {
        super(message);
    }
}
