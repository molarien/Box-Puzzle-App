package tools;

import boxes.Box;
import game.BoxGrid;

public class PlusShapeStamp implements ISpecialTool {

    @Override
    public void use(BoxGrid grid, int row, int col, char targetLetter) {
        // Center box
        applyToBox(grid, row, col, targetLetter);

        // Up (row - 1)
        if (row - 1 >= 0) applyToBox(grid, row - 1, col, targetLetter);

        // Down (row + 1)
        if (row + 1 < 8) applyToBox(grid, row + 1, col, targetLetter); // 8x8 grid

        // Left (col - 1)
        if (col - 1 >= 0) applyToBox(grid, row, col - 1, targetLetter);

        // Right (col + 1)
        if (col + 1 < 8) applyToBox(grid, row, col + 1, targetLetter);

        System.out.println("PlusShapeStamp applied at " + (row + 1) + "-" + (col + 1));
    }

    // Helper: null + bounds safe stamp
    private void applyToBox(BoxGrid grid, int r, int c, char letter) {
        Box box = grid.getBox(r, c);
        if (box != null) {
            box.setTopSurface(letter);
        }
    }

    @Override
    public String toString() {
        return "PlusShapeStamp";
    }
}