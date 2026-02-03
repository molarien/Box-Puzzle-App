package tools;

import exceptions.BoxAlreadyFixedException;
import exceptions.UnmovableFixedBoxException;
import game.BoxGrid;

/**
 * tools.ISpecialTool Interface
 * Defines the contract for all special tools in the game.
 * Uses the Strategy Pattern to apply different effects on the grid.
 */
public interface ISpecialTool {

    /**
     * Applies the tool's specific effect to the grid.
     * * @param grid The game grid where the modification will happen.
     * @param row The row index of the target box (0-7).
     * @param col The column index of the target box (0-7).
     * @param targetLetter The target letter for stamping tools (can be ignored by non-stamping tools).
     * @throws BoxAlreadyFixedException if tools.BoxFixer is used on a boxes.FixedBox.
     * @throws UnmovableFixedBoxException if a tool tries to move a boxes.FixedBox illegally.
     */
    void use(BoxGrid grid, int row, int col, char targetLetter) throws BoxAlreadyFixedException, UnmovableFixedBoxException;
}