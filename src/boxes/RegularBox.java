package boxes;

import java.util.Random;

public class RegularBox extends Box {

    public RegularBox() {
        super("R");
        calculateToolProbability();
    }

    private void calculateToolProbability() {
        Random rand = new Random();
        // 75% chance to have a tool, 25% to start empty
        if (rand.nextInt(100) < 75) {
            this.isEmpty = false; // will get a tool assigned by the grid
        } else {
            this.isEmpty = true; // definitely empty
            this.tool = null;
        }
    }
}