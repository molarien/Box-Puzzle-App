package boxes;

public class UnchangingBox extends Box {

    public UnchangingBox() {
        super("U");
        // boxes.UnchangingBox guaranteed to contain a SpecialTool (100% chance)
        this.isEmpty = false;
    }

    @Override
    public void setTopSurface(char c) {
        // OVERRIDE: Do nothing.
        // The top side letter remains the same afterwards.
        // System.out.println("Debug: boxes.UnchangingBox cannot be stamped.");
    }
}