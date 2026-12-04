package nangorblast.powerup.types;

import nangorblast.core.Position;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUp;
import nangorblast.powerup.PowerUpType;

/** Remote Detonator: membuka kemampuan memakai Remote Bomb. */
public class RemoteDetonator extends PowerUp {
    public RemoteDetonator(Position position) {
        super(position, PowerUpType.REMOTE_DETONATOR);
    }

    @Override
    protected void applyTo(Player player) {
        player.unlockRemote();
    }
}
