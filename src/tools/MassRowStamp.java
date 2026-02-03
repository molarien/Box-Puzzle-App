package tools;

import boxes.Box;
import game.BoxGrid;

public class MassRowStamp implements ISpecialTool {

    @Override
    public void use(BoxGrid grid, int row, int col, char targetLetter) {
        // Column argument is ignored; stamps the whole row.
        for (int c = 0; c < 8; c++) {
            Box box = grid.getBox(row, c);
            if (box != null) {
                box.setTopSurface(targetLetter);
            }
        }
        System.out.println("MassRowStamp applied to Row " + (row + 1));
    }

    @Override
    public String toString() {
        return "MassRowStamp";
    }
}