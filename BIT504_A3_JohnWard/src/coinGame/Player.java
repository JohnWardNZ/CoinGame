// BIT504
// John Ward
// 5144192
// Assessment 3

package coinGame;

import java.awt.Color;

public class Player extends Sprite {

    private static final int PLAYER_SIZE = 26;
    private static final int PLAYER_SPEED = 5;

    private boolean invulnerable = false;

    public Player() {
        setWidth(PLAYER_SIZE);
        setHeight(PLAYER_SIZE);
        setColor(new Color(80, 200, 255));
    }

    public int getSpeed() {
        return PLAYER_SPEED;
    }

    public boolean isInvulnerable() {
        return invulnerable;
    }

    public void setInvulnerable(boolean invulnerable) {
        this.invulnerable = invulnerable;

        // Visual indicator for invulnerability
        if (invulnerable) {
            setColor(new Color(255, 220, 100));
        } else {
            setColor(new Color(80, 200, 255));
        }
    }
}