package exceptions;

/**
 * Thrown when the tools.BoxFixer tool is used on a box that is already a boxes.FixedBox.
 */
public class BoxAlreadyFixedException extends Exception {

    public BoxAlreadyFixedException() {
        super("ERROR: This box is already a FixedBox and cannot be fixed again!");
    }

    public BoxAlreadyFixedException(String message) {
        super(message);
    }
}