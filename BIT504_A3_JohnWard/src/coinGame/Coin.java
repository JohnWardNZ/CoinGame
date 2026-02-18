// BIT504
// John Ward
// 5144192
// Assessment 3

package coinGame;

import java.awt.Color;

public class Coin extends Sprite {

    private static final int COIN_SIZE = 20;

    private boolean collected = false;

    public Coin() {
        setWidth(COIN_SIZE);
        setHeight(COIN_SIZE);
        setColor(new Color(255, 215, 0));
    }

    public boolean isCollected() {
        return collected;
    }

    public void setCollected(boolean collected) {
        this.collected = collected;
    }
}