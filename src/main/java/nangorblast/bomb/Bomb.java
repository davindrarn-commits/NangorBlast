package nangorblast.bomb;

import java.util.Objects;

import nangorblast.core.GameEntity;
import nangorblast.core.Position;
import nangorblast.core.Updatable;
import nangorblast.player.Player;

public abstract class Bomb implements GameEntity, Updatable {
    protected final Position position;
    protected final BombType type;
    protected final Player owner;
    protected final double fuseTime;
    protected double remainingFuseTime;
    protected final int blastRange;
    protected boolean active = true;
    protected boolean detonationRequested;

    protected Bomb(Position position, BombType type, Player owner,
                   double fuseTime, int blastRange) {
        this.position = Objects.requireNonNull(position, "position");
        this.type = Objects.requireNonNull(type, "type");
        this.owner = Objects.requireNonNull(owner, "owner");
        this.fuseTime = fuseTime;
        this.remainingFuseTime = fuseTime;
        this.blastRange = blastRange;
    }

    public void trigger() {
        if (active) {
            detonationRequested = true;
        }
    }

    public Explosion detonate() {
        if (!isReadyToDetonate()) {
            return null;
        }

        Explosion explosion = new Explosion(position, blastRange, owner, type);
        active = false;
        return explosion;
    }

    public abstract boolean isReadyToDetonate();

    public abstract int getBossDamage();

    public abstract boolean canDestroyReinforcedBlock();

    @Override
    public Position getPosition() {
        return position;
    }

    public BombType getType() {
        return type;
    }

    public Player getOwner() {
        return owner;
    }

    @Override
    public boolean isActive() {
        return active;
    }
}