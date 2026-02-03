package exceptions;

/**
 * Thrown when an opened box does not contain any SpecialTool.
 * This results in a wasted turn.
 */
public class EmptyBoxException extends Exception {

    public EmptyBoxException() {
        super("BOX IS EMPTY! Continuing to the next turn...");
    }

    public EmptyBoxException(String message) {
        super(message);
    }
}