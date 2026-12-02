package nangorblast.bomb;

import java.util.HashSet;
import java.util.Set;

import nangorblast.core.Direction;
import nangorblast.core.GameEntity;
import nangorblast.core.Position;
import nangorblast.core.Updatable;
import nangorblast.map.Map;
import nangorblast.player.DamageActivation;
import nangorblast.player.Player;

public final class Explosion implements GameEntity, Updatable {
    private final Position position;
    private final int blastRange;
    private final Player owner;
    private final BombType sourceBombType;
    private final double duration = 0.5;
    private final Set<Position> affectedTiles = new HashSet<>();
    private final DamageActivation damageActivation = new DamageActivation();

    private double elapsedTime;
    private boolean active = true;

    public Explosion(Position position, int blastRange, Player owner,
                     BombType sourceBombType) {
        this.position = position;
        this.blastRange = blastRange;
        this.owner = owner;
        this.sourceBombType = sourceBombType;
    }

    // Dipanggil sekali oleh GameWorld saat ledakan dibuat.
    public void calculateAffectedTiles(Map map) {
        affectedTiles.add(position);

        for (Direction direction : Direction.values()) {
            Position tile = position;

            for (int step = 0; step < blastRange; step++) {
                tile = tile.translate(direction);
                if (!map.isInside(tile)) {
                    break;
                }

                char symbol = map.getSymbol(tile);
                if (symbol == '#' || symbol == 'G') {
                    break;
                }

                if (symbol == 'D' || symbol == 'R') {
                    if (symbol == 'D' || canDestroyReinforcedBlock()) {
                        map.removeBreakableBlock(tile);
                    }
                    break;
                }

                affectedTiles.add(tile);
            }
        }
    }

    public boolean hits(Position tile) {
        return active && affectedTiles.contains(tile);
    }

    public DamageActivation getDamageActivation() {
        return damageActivation;
    }

    @Override
    public void update(double deltaTime) {
        if (!Double.isFinite(deltaTime) || deltaTime < 0.0) {
            throw new IllegalArgumentException(
                    "deltaTime harus terbatas dan nonnegatif");
        }
        if (!active) {
            return;
        }

        elapsedTime += deltaTime;
        if (elapsedTime >= duration - 1e-9) {
            active = false;
            owner.releaseBombCapacity();
        }
    }

    public int getBossDamage() {
        return sourceBombType == BombType.PUMPED ? 2 : 1;
    }

    public boolean canDestroyReinforcedBlock() {
        return sourceBombType == BombType.PUMPED;
    }

    @Override
    public Position getPosition() {
        return position;
    }

    public Player getOwner() {
        return owner;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public boolean blocksPlayerMovement() {
        return false;
    }
}