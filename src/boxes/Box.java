package boxes;

import exceptions.EmptyBoxException;
import game.Direction;
import tools.ISpecialTool;

import java.util.Random;

/**
 * Abstract boxes.Box Class
 * Represents a cubic box with 6 surfaces.
 * Handles the rolling logic (3D rotation simulation) and surface management.
 */
public abstract class Box {

    // Surface indices: 0=Top, 1=Bottom, 2=Front, 3=Back, 4=Left, 5=Right
    protected char[] surfaces;
    protected ISpecialTool tool;
    protected boolean isOpened;
    protected boolean isEmpty; // True if there is no tool in this box
    protected String typeLabel; // 'R', 'U', 'X'

    public Box(String typeLabel) {
        this.typeLabel = typeLabel;
        this.surfaces = new char[6];
        this.isOpened = false;
        generateRandomLetters();
    }

    /**
     * Generates random letters (A-H) for the 6 surfaces.
     * Rule: A letter cannot appear more than twice on the same box.
     */
    private void generateRandomLetters() {
        Random rand = new Random();
        int[] letterCounts = new int[8]; // A=0, B=1, ... H=7
        char[] alphabet = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'};

        for (int i = 0; i < 6; i++) {
            boolean added = false;
            while (!added) {
                int index = rand.nextInt(8);
                if (letterCounts[index] < 2) { // max 2 occurrences per letter
                    surfaces[i] = alphabet[index];
                    letterCounts[index]++;
                    added = true;
                }
            }
        }
    }

    /**
     * Simulates 3D rolling of the box.
     * Swaps surface characters based on direction.
     */
    public void roll(Direction dir) {
        char temp = surfaces[0]; // save old top

        switch (dir) {
            case UP: // Top -> Back -> Bottom -> Front -> Top
                surfaces[0] = surfaces[2]; // Front -> Top
                surfaces[2] = surfaces[1]; // Bottom -> Front
                surfaces[1] = surfaces[3]; // Back -> Bottom
                surfaces[3] = temp;        // Old Top -> Back
                break;
            case DOWN: // Top -> Front -> Bottom -> Back -> Top
                surfaces[0] = surfaces[3]; // Back -> Top
                surfaces[3] = surfaces[1]; // Bottom -> Back
                surfaces[1] = surfaces[2]; // Front -> Bottom
                surfaces[2] = temp;        // Old Top -> Front
                break;
            case LEFT: // Top -> Right -> Bottom -> Left -> Top
                surfaces[0] = surfaces[5]; // Right -> Top
                surfaces[5] = surfaces[1]; // Bottom -> Right
                surfaces[1] = surfaces[4]; // Left -> Bottom
                surfaces[4] = temp;        // Old Top -> Left
                break;
            case RIGHT: // Top -> Left -> Bottom -> Right -> Top
                surfaces[0] = surfaces[4]; // Left -> Top
                surfaces[4] = surfaces[1]; // Bottom -> Left
                surfaces[1] = surfaces[5]; // Right -> Bottom
                surfaces[5] = temp;        // Old Top -> Right
                break;
        }
    }

    /**
     * Opens the box.
     * @return The tool inside if exists and logic allows, otherwise null.
     * @throws EmptyBoxException if the box has no tool.
     */
    public ISpecialTool open() throws EmptyBoxException {
        isOpened = true;
        if (isEmpty || tool == null) {
            isEmpty = true; // keep state consistent
            throw new EmptyBoxException();
        }

        // Tool was taken; the box is now empty
        ISpecialTool foundTool = this.tool;
        this.tool = null;
        this.isEmpty = true;
        return foundTool;
    }

    // --- Getters & Setters ---

    public char getTopSurface() {
        return surfaces[0];
    }

    // Subclasses can override this (e.g., UnchangingBox)
    public void setTopSurface(char c) {
        surfaces[0] = c;
    }

    public char[] getAllSurfaces() {
        return surfaces.clone();
    }

    // Used when assigning a tool during grid setup
    public void setTool(ISpecialTool tool) {
        this.tool = tool;
        this.isEmpty = (tool == null);
    }

    // Helper used during grid initialization
    public boolean shouldHaveTool() {
        return !isEmpty;
    }

    /**
     * Returns the formatted string for grid display: | TYPE-LETTER-STATUS |
     * Example: | R-A-M | (Regular, A on top, Mystery)
     * Example: | R-A-O | (Regular, A on top, Opened/Empty)
     */
    @Override
    public String toString() {
        char status = 'M'; // closed / unknown

        if (isOpened || (this instanceof FixedBox)) {
            // FixedBox is always displayed as opened on the grid
            status = 'O';
        }

        return " " + typeLabel + "-" + surfaces[0] + "-" + status + " ";
    }

    // Used by the BoxFlipper tool
    public void flipUpsideDown() {
        char temp = surfaces[0];
        surfaces[0] = surfaces[1]; // Bottom -> Top
        surfaces[1] = temp;        // Top -> Bottom
    }
}