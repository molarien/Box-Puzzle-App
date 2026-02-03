package tools;

import boxes.Box;
import boxes.FixedBox;
import exceptions.BoxAlreadyFixedException;
import game.BoxGrid;

public class BoxFixer implements ISpecialTool {

    @Override
    public void use(BoxGrid grid, int row, int col, char targetLetter) throws BoxAlreadyFixedException {
        Box currentBox = grid.getBox(row, col);

        if (currentBox instanceof FixedBox) {
            throw new BoxAlreadyFixedException();
        }

        // Create an identical FixedBox copy (same surface letters)
        FixedBox newFixedBox = new FixedBox(currentBox.getAllSurfaces());

        grid.replaceBox(row, col, newFixedBox);
        System.out.println("BoxFixer applied at " + (row + 1) + "-" + (col + 1) + ". Box is now FIXED.");
    }

    @Override
    public String toString() {
        return "BoxFixer";
    }
}