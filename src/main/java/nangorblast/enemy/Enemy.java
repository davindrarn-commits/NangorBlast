package nangorblast.enemy;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import nangorblast.core.Direction;
import nangorblast.core.GameEntity;
import nangorblast.core.GameWorld;
import nangorblast.core.Position;
import nangorblast.core.Updatable;
import nangorblast.player.DamageActivation;
import nangorblast.player.Player;

/**
 * Kelas dasar semua musuh (F05.1): Normal Enemy dan Boss.
 *
 * Pergerakan berbasis tile: speed = tile per detik. Setiap update menambah
 * "progress"; saat progress >= 1, enemy maju satu tile (sama seperti Player).
 * Semua timer dihitung dari deltaTime (aturan Updatable).
 */
public abstract class Enemy implements GameEntity, Updatable {
    protected final GameWorld world;
    protected Position position;
    protected int health;
    protected final double speed;
    protected final int scoreValue;
    protected boolean active = true;
    protected Direction direction = Direction.DOWN;

    private double moveProgress;

    /** Sumber damage (mis. Explosion) yang sudah mengenai enemy ini; satu sumber = satu kali damage. */
    private final Set<Object> damageSources = Collections.newSetFromMap(new IdentityHashMap<>());

    protected Enemy(GameWorld world, Position position, int health, double speed, int scoreValue) {
        this.world = Objects.requireNonNull(world, "world");
        this.position = Objects.requireNonNull(position, "position");
        if (health <= 0) {
            throw new IllegalArgumentException("health enemy harus positif: " + health);
        }
        if (speed < 0.0 || !Double.isFinite(speed)) {
            throw new IllegalArgumentException("speed enemy tidak valid: " + speed);
        }
        this.health = health;
        this.speed = speed;
        this.scoreValue = scoreValue;
    }

    @Override
    public final void update(double deltaTime) {
        if (!Double.isFinite(deltaTime) || deltaTime < 0.0) {
            throw new IllegalArgumentException("deltaTime harus terbatas dan nonnegatif");
        }
        if (!active) {
            return;
        }
        onUpdate(deltaTime);
    }

    /** Perilaku spesifik tiap jenis enemy (Template Method). */
    protected abstract void onUpdate(double deltaTime);

    // ------------------------------------------------------------ pergerakan

    /**
     * Mencoba bergerak satu tile ke arah tertentu sesuai kecepatan.
     * @return true bila enemy benar-benar berpindah tile pada update ini.
     */
    protected boolean move(Direction dir, double deltaTime) {
        if (dir == null) {
            return false;
        }
        direction = dir;
        moveProgress += speed * deltaTime;
        if (moveProgress < 1.0) {
            return false;
        }
        Position next = position.translate(dir);
        if (!canEnter(next)) {
            moveProgress = 1.0; // tunggu di tempat, coba lagi update berikutnya
            return false;
        }
        moveProgress -= 1.0;
        position = next;
        onMoved();
        return true;
    }

    /** Bergerak satu langkah menuju target memakai jalur terpendek (BFS). */
    protected boolean moveTowards(Position target, double deltaTime) {
        if (target == null || target.equals(position)) {
            return false;
        }
        Optional<Direction> step = EnemyPathfinder.nextStep(
                world.getCurrentMap(), position, target, this::canPathThrough);
        if (step.isEmpty()) {
            moveProgress = Math.min(moveProgress + speed * deltaTime, 1.0);
            return false;
        }
        return move(step.get(), deltaTime);
    }

    /** Tile boleh dimasuki: walkable, dan tidak ada entitas penghalang (bomb, enemy lain). */
    protected boolean canEnter(Position tile) {
        if (!world.getCurrentMap().isWalkable(tile)) {
            return false;
        }
        return world.getEntitiesAt(tile).stream()
                .noneMatch(entity -> entity != this && entity.blocksPlayerMovement());
    }

    /** Untuk pencarian jalur: penghalang statis/bomb dihindari, enemy lain dianggap bisa minggir. */
    protected boolean canPathThrough(Position tile) {
        if (!world.getCurrentMap().isWalkable(tile)) {
            return false;
        }
        return world.getEntitiesAt(tile).stream()
                .noneMatch(entity -> entity != this && entity.blocksPlayerMovement()
                        && !(entity instanceof Enemy));
    }

    /** Hook setelah enemy berpindah tile. Kontak dengan Player diperiksa GameWorld. */
    protected void onMoved() {
    }

    // ------------------------------------------------------------ damage

    /**
     * Menerima damage dari suatu sumber (mis. Explosion). Sumber yang sama hanya
     * memberi damage satu kali, walau enemy tetap berada di area ledakan.
     * @return true bila damage benar-benar diterapkan.
     */
    public boolean takeHit(Object source, int amount) {
        if (!active || !canBeDamaged() || !damageSources.add(source)) {
            return false;
        }
        takeDamage(amount);
        return true;
    }

    public void takeDamage(int amount) {
        if (amount <= 0 || !active || !canBeDamaged()) {
            return;
        }
        health = Math.max(0, health - amount);
        onDamaged(amount);
        if (health == 0) {
            deactivate();
        }
    }

    /** Normal Enemy selalu bisa diserang; Boss hanya saat rentan. */
    public boolean canBeDamaged() {
        return true;
    }

    protected void onDamaged(int amount) {
    }

    /** Kontak dengan Player: Player kehilangan 1 nyawa (kecuali sedang kebal). */
    public void onContact(Player player) {
        if (active) {
            player.takeDamage(new DamageActivation(), world);
        }
    }

    public boolean isDefeated() {
        return health <= 0;
    }

    protected void deactivate() {
        active = false;
    }

    // ------------------------------------------------------------ tampilan & akses

    /** Simbol untuk renderer CLI. */
    public abstract char getSymbol();

    @Override
    public Position getPosition() { return position; }

    @Override
    public boolean isActive() { return active; }

    public int getHealth() { return health; }
    public double getSpeed() { return speed; }
    public int getScoreValue() { return scoreValue; }
    public Direction getDirection() { return direction; }
}
