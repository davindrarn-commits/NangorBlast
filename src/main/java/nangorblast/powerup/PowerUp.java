package nangorblast.powerup;

import java.util.Objects;

import nangorblast.core.GameEntity;
import nangorblast.core.Position;
import nangorblast.player.Player;

/**
 * Item Power-Up (F06). Diambil saat Player memasuki tilenya, lalu dihapus dari map.
 * Tidak bisa diambil enemy, tidak menghalangi gerak, dan tidak hancur oleh Explosion.
 * Efek berlaku sampai permainan berakhir / restart (tidak hilang saat kehilangan nyawa).
 *
 * collect() = Template Method; tiap jenis cukup meng-override applyTo().
 */
public abstract class PowerUp implements GameEntity {
    private final Position position;
    private final PowerUpType type;
    private boolean active = true;

    protected PowerUp(Position position, PowerUpType type) {
        this.position = Objects.requireNonNull(position, "position");
        this.type = Objects.requireNonNull(type, "type");
    }

    /** Dipanggil GameWorld saat Player berada di tile Power-Up. */
    public final boolean collect(Player player) {
        Objects.requireNonNull(player, "player");
        if (!active) {
            return false;
        }
        applyTo(player);
        deactivate();
        return true;
    }

    /** Efek Power-Up terhadap Player. */
    protected abstract void applyTo(Player player);

    public void deactivate() {
        active = false;
    }

    @Override
    public Position getPosition() { return position; }

    @Override
    public boolean isActive() { return active; }

    /** Power-Up bisa diinjak Player. */
    @Override
    public boolean blocksPlayerMovement() { return false; }

    public PowerUpType getType() { return type; }

    public char getSymbol() { return type.getSymbol(); }
}
