package nangorblast.bomb;

import nangorblast.core.Position;
import nangorblast.player.Player;

public final class RemoteBomb extends Bomb {
    public RemoteBomb(Position position, Player owner) {
        super(position, BombType.REMOTE, owner, 0.0, owner.getBlastRange());
    }

    @Override
    public void update(double deltaTime) {
        // remote menunggu trigger dari DETONATE atau ledakan lain
    }

    @Override
    public boolean isReadyToDetonate() {
        return active && detonationRequested;
    }

    @Override
    public int getBossDamage() {
        return 1;
    }

    @Override
    public boolean canDestroyReinforcedBlock() {
        return false;
    }
}