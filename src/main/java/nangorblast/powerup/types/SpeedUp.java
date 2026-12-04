package nangorblast.powerup.types;

import nangorblast.core.Position;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUp;
import nangorblast.powerup.PowerUpType;

/** Speed Up: kecepatan +50% kecepatan awal (bonus maksimum 100%, dibatasi di Player). */
public class SpeedUp extends PowerUp {
    public SpeedUp(Position position) {
        super(position, PowerUpType.SPEED_UP);
    }

    @Override
    protected void applyTo(Player player) {
        player.increaseSpeed();
    }
}
