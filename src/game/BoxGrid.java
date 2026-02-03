package game;

import boxes.Box;
import boxes.FixedBox;
import boxes.RegularBox;
import boxes.UnchangingBox;
import exceptions.UnmovableFixedBoxException;
import tools.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/* ANSWER TO COLLECTIONS QUESTION:
 * I used a List<List<Box>> backed by ArrayLists to represent the 8x8 grid.
 * It makes (row, col) access simple, and in this game we mostly read/replace cells
 * instead of inserting/removing elements.
 */


public class BoxGrid {

    // 8x8 Grid structure using nested Lists
    private List<List<Box>> boxMatrix;
    private final int GRID_SIZE = 8;

    // Tracks which boxes were rolled in the most recent Stage 1 (current turn)
    private final boolean[][] rolledThisTurn = new boolean[GRID_SIZE][GRID_SIZE];

    public BoxGrid() {
        this.boxMatrix = new ArrayList<>();
        initializeGrid();
    }

    /**
     * Initializes the grid with random boxes based on probabilities.
     * boxes.RegularBox: 85%, boxes.UnchangingBox: 10%, boxes.FixedBox: 5%
     */
    private void initializeGrid() {
        Random rand = new Random();

        for (int i = 0; i < GRID_SIZE; i++) {
            List<Box> row = new ArrayList<>();
            for (int j = 0; j < GRID_SIZE; j++) {
                int chance = rand.nextInt(100);
                Box newBox;

                // Pick box type
                if (chance < 85) {
                    newBox = new RegularBox();
                    // RegularBox may start with a tool depending on its own probability.
                    // If it should have one, assign a random tool.
                    if (newBox.shouldHaveTool()) {
                        newBox.setTool(generateRandomTool());
                    }
                } else if (chance < 95) { // 85 + 10 = 95
                    newBox = new UnchangingBox();
                    // UnchangingBox always has a tool.
                    newBox.setTool(generateRandomTool());
                } else {
                    newBox = new FixedBox();
                    // FixedBox never has a tool.
                }

                row.add(newBox);
            }
            boxMatrix.add(row);
        }
    }

    /**
     * Generates a random SpecialTool instance.
     * Used during grid initialization.
     */
    private ISpecialTool generateRandomTool() {
        Random rand = new Random();
        int toolType = rand.nextInt(5);

        switch (toolType) {
            case 0: return new PlusShapeStamp();
            case 1: return new MassRowStamp();
            case 2: return new MassColumnStamp();
            case 3: return new BoxFlipper();
            case 4: return new BoxFixer();
            default: return new PlusShapeStamp();
        }
    }

    /**
     * Handles the Domino Effect rolling logic.
     * Validates if the selection is an edge box and manages boxes.FixedBox blocking.
     * * @param row Row index (0-7)
     * @param col Column index (0-7)
     * @param dir game.Direction to roll
     * @throws UnmovableFixedBoxException if the selected STARTING box is fixed.
     * @return boolean true if rolling happened, false if logic failed (e.g. not edge).
     */
    public boolean selectAndRoll(int row, int col, Direction dir) throws UnmovableFixedBoxException {
        
        clearRolledFlags();
// 1) Must be an edge box
        if (!isEdge(row, col)) {
            System.out.println("INCORRECT INPUT: The chosen box is not on any of the edges.");
            return false;
        }

        // 2) Starting box cannot be FixedBox
        Box startBox = getBox(row, col);
        if (startBox instanceof FixedBox) {
            throw new UnmovableFixedBoxException();
        }

        // 3) Roll along the chosen direction until a FixedBox blocks the path
        // (Domino effect)

        switch (dir) {
            case RIGHT: // row -> right
                for (int c = col; c < GRID_SIZE; c++) {
                    Box b = getBox(row, c);
                    if (b instanceof FixedBox) break;
                    b.roll(Direction.RIGHT);

                    rolledThisTurn[row][c] = true;
}
                break;

            case LEFT: // row -> left
                for (int c = col; c >= 0; c--) {
                    Box b = getBox(row, c);
                    if (b instanceof FixedBox) break;
                    b.roll(Direction.LEFT);

                    rolledThisTurn[row][c] = true;
}
                break;

            case DOWN: // column -> down
                for (int r = row; r < GRID_SIZE; r++) {
                    Box b = getBox(r, col);
                    if (b instanceof FixedBox) break;
                    b.roll(Direction.DOWN);

                    rolledThisTurn[r][col] = true;
}
                break;

            case UP: // column -> up
                for (int r = row; r >= 0; r--) {
                    Box b = getBox(r, col);
                    if (b instanceof FixedBox) break;
                    b.roll(Direction.UP);

                    rolledThisTurn[r][col] = true;
}
                break;
        }

        return true; // success
    }

        // Clears the rolled markers before a new Stage 1 action
    private void clearRolledFlags() {
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                rolledThisTurn[r][c] = false;
            }
        }
    }

    /**
     * @return true if the given coordinate was rolled in the most recent Stage 1 of the current turn.
     */
    public boolean wasRolledInPreviousStage(int row, int col) {
        return isValidCoordinate(row, col) && rolledThisTurn[row][col];
    }

// Helper: checks if a coordinate is on the edge
    private boolean isEdge(int row, int col) {
        return row == 0 || row == GRID_SIZE - 1 || col == 0 || col == GRID_SIZE - 1;
    }

    // Grid access helpers
    public Box getBox(int row, int col) {
        if (isValidCoordinate(row, col)) {
            return boxMatrix.get(row).get(col);
        }
        return null;
    }

    public void replaceBox(int row, int col, Box newBox) {
        if (isValidCoordinate(row, col)) {
            boxMatrix.get(row).set(col, newBox);
        }
    }

    private boolean isValidCoordinate(int r, int c) {
        return r >= 0 && r < GRID_SIZE && c >= 0 && c < GRID_SIZE;
    }

    public int getSize() {
        return GRID_SIZE;
    }
}