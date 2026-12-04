package nangorblast.powerup.types;

import nangorblast.core.Position;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUp;
import nangorblast.powerup.PowerUpType;

/** Fire Up: blastRange +1 tile (maksimum 5, dibatasi di Player). */
public class FireUp extends PowerUp {
    public FireUp(Position position) {
        super(position, PowerUpType.FIRE_UP);
    }

    @Override
    protected void applyTo(Player player) {
        player.increaseBlastRange();
    }
}
