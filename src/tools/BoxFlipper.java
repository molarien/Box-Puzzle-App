package tools;

import boxes.Box;
import boxes.FixedBox;
import exceptions.UnmovableFixedBoxException;
import game.BoxGrid;

public class BoxFlipper implements ISpecialTool {

    @Override
    public void use(BoxGrid grid, int row, int col, char targetLetter) throws UnmovableFixedBoxException {
        Box box = grid.getBox(row, col);

        if (box instanceof FixedBox) {
            throw new UnmovableFixedBoxException("Cannot flip a FixedBox!");
        }

        box.flipUpsideDown();
        System.out.println("BoxFlipper used at " + (row + 1) + "-" + (col + 1));
    }

    @Override
    public String toString() {
        return "BoxFlipper";
    }
}