package nangorblast.powerup.types;

import nangorblast.core.Position;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUp;
import nangorblast.powerup.PowerUpType;

/** Heart: nyawa +1 (maksimum 5, dibatasi di Player). */
public class Heart extends PowerUp {
    public Heart(Position position) {
        super(position, PowerUpType.HEART);
    }

    @Override
    protected void applyTo(Player player) {
        player.addLife();
    }
}
