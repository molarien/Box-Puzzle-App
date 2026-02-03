package boxes;

import game.Direction;

public class FixedBox extends Box {

    public FixedBox() {
        super("X");
        // FixedBoxes can never contain a SpecialTool (0% chance)
        this.isEmpty = true;
        this.tool = null;
        this.isOpened = true; // Keep it displayed as opened ("O") on the grid
    }

    /**
     * Creates an "identical copy" FixedBox by copying the given surface letters.
     * This is used by BoxFixer to preserve the current box appearance while making it fixed.
     */
    public FixedBox(char[] surfacesToCopy) {
        super("X");
        // FixedBoxes can never contain a SpecialTool (0% chance)
        this.isEmpty = true;
        this.tool = null;
        this.isOpened = true;

        if (surfacesToCopy != null && surfacesToCopy.length == 6) {
            this.surfaces = surfacesToCopy.clone();
        }
    }


    @Override
    public void roll(Direction dir) {
        // OVERRIDE: Do nothing.
        // boxes.FixedBox cannot be rolled in any direction.
    }

    @Override
    public void setTopSurface(char c) {
        // OVERRIDE: Do nothing.
        // Its top side stays the same at all times.
    }

    @Override
    public void flipUpsideDown() {
        // OVERRIDE: Do nothing. Cannot be flipped.
    }
}