package tools;

import boxes.Box;
import game.BoxGrid;

public class MassColumnStamp implements ISpecialTool {

    @Override
    public void use(BoxGrid grid, int row, int col, char targetLetter) {
        // Row argument is ignored; stamps the whole column.
        for (int r = 0; r < 8; r++) {
            Box box = grid.getBox(r, col);
            if (box != null) {
                box.setTopSurface(targetLetter);
            }
        }
        System.out.println("MassColumnStamp applied to Column " + (col + 1));
    }

    @Override
    public String toString() {
        return "MassColumnStamp";
    }
}