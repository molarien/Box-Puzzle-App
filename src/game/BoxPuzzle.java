package game;

import boxes.Box;
import exceptions.BoxAlreadyFixedException;
import exceptions.EmptyBoxException;
import exceptions.UnmovableFixedBoxException;
import tools.ISpecialTool;
import tools.MassRowStamp;
import tools.MassColumnStamp;

import java.util.Scanner;

public class BoxPuzzle {

    private BoxGrid grid;
    private ConsoleMenu menu;
    private char targetLetter;
    private int currentTurn;
    private final int MAX_TURNS = 5;

    public BoxPuzzle() {
        this.grid = new BoxGrid();
        this.menu = new ConsoleMenu();
        this.currentTurn = 1;
        this.targetLetter = generateRandomTargetLetter();
    }

    private char generateRandomTargetLetter() {
        // Random letter between A and H
        return (char) ('A' + (int)(Math.random() * 8));
    }

    public void run() {
        System.out.println("Welcome to Box Top Side Matching Puzzle App.");
        System.out.println("Your goal is to maximize the letter \"" + targetLetter + "\" on the top sides.");

        while (currentTurn <= MAX_TURNS) {
            System.out.println("\n======> TURN " + currentTurn + ":");
            menu.printGrid();

            // --- OPTIONAL: View boxes.Box Surfaces ---
            menu.handleViewSurfaces();

            // --- STAGE 1: Roll Edge boxes.Box ---
            System.out.println("\n---> TURN " + currentTurn + " - FIRST STAGE:");
            boolean rollSuccess = false;

            try {
                // Keep asking until the user rolls a valid edge box (or an exception happens).
                rollSuccess = handleRollingStage();
            } catch (UnmovableFixedBoxException e) {
                System.out.println(e.getMessage());
                System.out.println("Turn is wasted!");
                endTurn();
                continue; // next turn
            }

            if (!rollSuccess) {
                // (Should not happen often because input is validated in the loop.)
            }

            menu.printGrid(); // show grid after rolling

            // --- STAGE 2: Open boxes.Box & Get Tool ---
            System.out.println("\n---> TURN " + currentTurn + " - SECOND STAGE:");
            try {
                ISpecialTool tool = handleOpeningStage();
                if (tool != null) {
                    System.out.println("The box contains a SpecialTool --> " + tool.toString());

                    // GENERICS (Assignment Requirement)
                    useToolGeneric(tool);
                }
            } catch (EmptyBoxException e) {
                System.out.println(e.getMessage()); // "Turn wasted"
                // turn ends, continue
            } catch (BoxAlreadyFixedException | UnmovableFixedBoxException e) {
                System.out.println(e.getMessage());
                System.out.println("Turn is wasted due to illegal tool usage!");
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }

            endTurn();
        }

        // GAME OVER
        System.out.println("\n********* GAME OVER *********");
        menu.printGrid();
        calculateScore();
    }

    private void endTurn() {
        currentTurn++;
    }

    private void calculateScore() {
        int score = 0;
        for (int r = 0; r < grid.getSize(); r++) {
            for (int c = 0; c < grid.getSize(); c++) {
                if (grid.getBox(r, c).getTopSurface() == targetLetter) {
                    score++;
                }
            }
        }
        System.out.println("THE TOTAL NUMBER OF TARGET LETTER \"" + targetLetter + "\" IN THE BOX GRID --> " + score);
        if (score > 0) {
            System.out.println("The game has been SUCCESSFULLY completed!");
        } else {
            System.out.println("FAILURE: No target letters matched.");
        }
    }

    // --- STAGE HANDLERS ---

    private boolean handleRollingStage() throws UnmovableFixedBoxException {
        while (true) {
            System.out.print("Please enter the location of the edge box you want to roll: ");
            int[] coords = menu.getCoordinateInput();
            if (coords == null) continue; // invalid format

            int r = coords[0];
            int c = coords[1];

            // Choose direction
            System.out.print("The chosen box can be rolled to either " + getPossibleDirs(r, c) + ": ");
            int dirChoice = menu.getIntInput();
            Direction dir = mapInputToDirection(r, c, dirChoice);

            if (dir == null) {
                System.out.println("Invalid direction selected.");
                continue;
            }

            // Try rolling
            // selectAndRoll throws if the starting box is fixed.
            boolean success = grid.selectAndRoll(r, c, dir);
            if (success) return true;
        }
    }

    private ISpecialTool handleOpeningStage() throws EmptyBoxException {
        while (true) {
            System.out.print("Please enter the location of the box you want to open: ");
            int[] coords = menu.getCoordinateInput();
            if (coords == null) continue;

            int r = coords[0];
            int c = coords[1];

            // RULE: You can ONLY open a box that was rolled in Stage 1 of the same turn.
            if (!grid.wasRolledInPreviousStage(r, c)) {
                System.out.println("INCORRECT INPUT: You can only open a box that was rolled in the previous stage.");
                continue;
            }

            Box b = grid.getBox(r, c);
            return b.open(); // throws EmptyBoxException if empty
        }
    }

    // --- Generic tool usage (assignment requirement) ---
    /**
 * Applies a SpecialTool using generics (assignment requirement).
 */

    public <T extends ISpecialTool> void useToolGeneric(T tool) throws BoxAlreadyFixedException, UnmovableFixedBoxException {

        // Some tools expect a row-only or column-only input (Mass stamps).
        if (tool instanceof MassRowStamp) {
            System.out.print("Please enter the row you want to stamp (e.g., R3): ");

            Integer rowIndex = null;
            while (rowIndex == null) {
                rowIndex = menu.getRowIndexInput();
            }

            tool.use(grid, rowIndex, 0, targetLetter);
            return;
        }

        if (tool instanceof MassColumnStamp) {
            System.out.print("Please enter the column you want to stamp (e.g., C6): ");

            Integer colIndex = null;
            while (colIndex == null) {
                colIndex = menu.getColumnIndexInput();
            }

            tool.use(grid, 0, colIndex, targetLetter);
            return;
        }

        // Default: coordinate based tool usage
        System.out.print("Please enter the location of the box to use this SpecialTool: ");

        int[] coords = null;
        while (coords == null) {
            coords = menu.getCoordinateInput();
        }

        tool.use(grid, coords[0], coords[1], targetLetter);
    }

    // Returns the valid direction options for a given edge position
    private String getPossibleDirs(int r, int c) {
        // Top-left corner (R1-C1)
        if (r == 0 && c == 0) return "[1] Right or [2] Down";
        // Top-right corner (R1-C8)
        if (r == 0 && c == 7) return "[1] Left or [2] Down";
        // Bottom-left corner (R8-C1)
        if (r == 7 && c == 0) return "[1] Right or [2] Up";
        // Bottom-right corner (R8-C8)
        if (r == 7 && c == 7) return "[1] Left or [2] Up";

        // Edges (single option)
        if (r == 0) return "[1] Down";
        if (r == 7) return "[1] Up";
        if (c == 0) return "[1] Right";
        if (c == 7) return "[1] Left";

        return "Unknown";
    }

    // Maps the user's numeric choice to a Direction
    private Direction mapInputToDirection(int r, int c, int choice) {
        // Corners
        if (r == 0 && c == 0) return (choice == 1) ? Direction.RIGHT : Direction.DOWN;

        // For R1-C8: 1 -> LEFT, 2 -> DOWN
        if (r == 0 && c == 7) return (choice == 1) ? Direction.LEFT : Direction.DOWN;

        if (r == 7 && c == 0) return (choice == 1) ? Direction.RIGHT : Direction.UP;
        if (r == 7 && c == 7) return (choice == 1) ? Direction.LEFT : Direction.UP;

        // Edges
        if (r == 0) return Direction.DOWN;
        if (r == 7) return Direction.UP;
        if (c == 0) return Direction.RIGHT;
        if (c == 7) return Direction.LEFT;

        return null; // invalid case
    }


    // ==========================================
    // INNER CLASS: ConsoleMenu
    // Handles UI, Input Parsing, and Printing
    // ==========================================
    private class ConsoleMenu {
        private Scanner scanner;

        public ConsoleMenu() {
            this.scanner = new Scanner(System.in);
        }

        public void printGrid() {
            System.out.println("\n      C1      C2      C3      C4      C5      C6      C7      C8");
            System.out.println("   -----------------------------------------------------------------");
            for (int r = 0; r < grid.getSize(); r++) {
                System.out.print("R" + (r + 1) + " |");
                for (int c = 0; c < grid.getSize(); c++) {
                    Box b = grid.getBox(r, c);
                    System.out.print(b.toString() + "|");
                }
                System.out.println("\n   -----------------------------------------------------------------");
            }
        }

        public void handleViewSurfaces() {
            System.out.print("---> Do you want to view all surfaces of a box? [1] Yes or [2] No? ");
            int choice = getIntInput();
            if (choice == 1) {
                System.out.print("Please enter the location of the box you want to view: ");
                int[] coords = getCoordinateInput();
                if (coords != null) {
                    printCubeDiagram(grid.getBox(coords[0], coords[1]));
                }
            }
        }

        // Parses input like "R1-C2" or "1-2"
        public int[] getCoordinateInput() {
            try {
                String input = scanner.next().toUpperCase().trim();
                int r, c;

                // Expected formats: "R1-C2" or "1-2"
                if (!input.contains("-")) {
                    System.out.println("Invalid format. Use R1-C1.");
                    return null;
                }

                String[] parts = input.split("-");
                if (parts.length != 2) {
                    System.out.println("Invalid format. Use R1-C1.");
                    return null;
                }

                String rPart = parts[0].startsWith("R") ? parts[0].substring(1) : parts[0];
                String cPart = parts[1].startsWith("C") ? parts[1].substring(1) : parts[1];

                r = Integer.parseInt(rPart) - 1;
                c = Integer.parseInt(cPart) - 1;

                if (r >= 0 && r < 8 && c >= 0 && c < 8) {
                    return new int[]{r, c};
                } else {
                    System.out.println("Coordinates out of bounds.");
                    return null;
                }
            } catch (Exception e) {
                System.out.println("Invalid input format.");
                scanner.nextLine(); // Clear buffer
                return null;
            }
        }



        /**
         * Parses row-only input such as "R3" or "3" (also accepts "R3-C5" and extracts the row part).
         * @return 0-based row index, or null if invalid.
         */
        public Integer getRowIndexInput() {
            try {
                String input = scanner.next().toUpperCase().trim();

                // If user enters full coordinate like R3-C5, keep only the row token.
                if (input.contains("-")) {
                    input = input.split("-")[0];
                }

                if (input.startsWith("R")) {
                    input = input.substring(1);
                }

                int r = Integer.parseInt(input) - 1;

                if (r >= 0 && r < 8) {
                    return r;
                }

                System.out.println("Row out of bounds.");
                return null;

            } catch (Exception e) {
                System.out.println("Invalid row format. Use R1..R8.");
                return null;
            }
        }

        /**
         * Parses column-only input such as "C6" or "6" (also accepts "R3-C6" and extracts the column part).
         * @return 0-based column index, or null if invalid.
         */
        public Integer getColumnIndexInput() {
            try {
                String input = scanner.next().toUpperCase().trim();

                // If user enters full coordinate like R3-C6, keep only the column token.
                if (input.contains("-")) {
                    String[] parts = input.split("-");
                    if (parts.length > 1) {
                        input = parts[1];
                    }
                }

                if (input.startsWith("C")) {
                    input = input.substring(1);
                }

                int c = Integer.parseInt(input) - 1;

                if (c >= 0 && c < 8) {
                    return c;
                }

                System.out.println("Column out of bounds.");
                return null;

            } catch (Exception e) {
                System.out.println("Invalid column format. Use C1..C8.");
                return null;
            }
        }

        public int getIntInput() {
            try {
                return scanner.nextInt();
            } catch (Exception e) {
                scanner.next(); // Clear buffer
                return -1;
            }
        }

        // ASCII Cube Diagram
        private void printCubeDiagram(Box b) {
            char[] s = b.getAllSurfaces(); // 0:Top, 1:Bot, 2:Front, 3:Back, 4:Left, 5:Right
            /*
 * Cube net layout (matches the homework figure):
 * Back on top, then Left-Top-Right, Front below, Bottom at the bottom.
 */

            // Note: Cube net layout follows the homework figure.
            System.out.println("     -----");
            System.out.println("     | " + s[3] + " |"); // Back
            System.out.println(" -------------");
            System.out.println(" | " + s[4] + " | " + s[0] + " | " + s[5] + " |"); // Left, Top, Right
            System.out.println(" -------------");
            System.out.println("     | " + s[2] + " |"); // Front
            System.out.println("     -----");
            System.out.println("     | " + s[1] + " |"); // Bottom
            System.out.println("     -----");
        }
    }
}