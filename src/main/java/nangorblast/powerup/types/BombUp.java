package nangorblast.powerup.types;

import nangorblast.core.Position;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUp;
import nangorblast.powerup.PowerUpType;

/** Bomb Up: bombCapacity +1 (maksimum 3, dibatasi di Player). */
public class BombUp extends PowerUp {
    public BombUp(Position position) {
        super(position, PowerUpType.BOMB_UP);
    }

    @Override
    protected void applyTo(Player player) {
        player.increaseBombCapacity();
    }
}
