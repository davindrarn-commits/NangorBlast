package nangorblast.player;

import java.util.Objects;

import nangorblast.bomb.Bomb;
import nangorblast.bomb.BombType;
import nangorblast.bomb.NormalBomb;
import nangorblast.bomb.PumpedBomb;
import nangorblast.bomb.RemoteBomb;
import nangorblast.core.Direction;
import nangorblast.core.GameEntity;
import nangorblast.core.GameState;
import nangorblast.core.GameWorld;
import nangorblast.core.Position;
import nangorblast.core.Updatable;

public class Player implements Updatable {
    private static final int MAX_LIVES = 5;
    private static final int MAX_BOMB_CAPACITY = 3;
    private static final int MAX_BLAST_RANGE = 5;
    private static final double BASE_SPEED = 4.0; // tile per detik
    private static final double INVULNERABILITY_SECONDS = 1.5;
    private static final double EPSILON = 1e-9; //toleransi pembulatan double -> yang sangat dekat 0 diangap habis
    private final Position spawn;
    private Position position;
    private Direction direction = Direction.DOWN;
    private Direction requestedDirection;
    private double distanceUntilNextStep;

    private int lives = 3;
    private boolean respawning;
    private double invulnerabilityTimer;

    private int bombCapacity = 1;
    private int activeBombs;
    private int blastRange = 1;
    private double speed = BASE_SPEED;
    private boolean remoteUnlocked;
    private BombType selectedBombType = BombType.NORMAL;

    public Player(Position spawn) {
        this.spawn = Objects.requireNonNull(spawn, "spawn");
        this.position = spawn;
    }

    public void requestMove(Direction direction) {
        Objects.requireNonNull(direction, "direction");
        if (lives > 0 && !respawning) {
            requestedDirection = direction;
        }
    }

    // dipanggil sekali per tick oleh Gameworld
    public void move(Direction direction, double deltaTime, GameWorld world) {
        validateDeltaTime(deltaTime);
        if (world.getGameState() == GameState.PLAYING) {
            requestMove(direction);
        }
    }

    public void updateMovement(double deltaTime, GameWorld world) {
        validateDeltaTime(deltaTime);
        if (world.getGameState() != GameState.PLAYING || lives == 0 || respawning) {
            return;
        }

        // perhitungan jarak tempuh per tick
        double movementMultiplier =
                world.getCurrentMap().getPlayerMovementMultiplier(position);
        double stepDistance = speed * movementMultiplier * deltaTime;
        double remainingDistance = distanceUntilNextStep > 0.0
                ? distanceUntilNextStep - stepDistance
                : 0.0;
        distanceUntilNextStep = Math.max(0.0, remainingDistance);

        if (requestedDirection == null || remainingDistance > EPSILON) {
            return;
        }

        Direction nextDirection = requestedDirection;
        clearMovementRequest();

        Position next = position.translate(nextDirection);

        if (!world.canPlayerEnter(next)) {
            return;
        }

        position = next;
        direction = nextDirection;
        distanceUntilNextStep = Math.max(0.0, 1.0 + remainingDistance);
        world.onPlayerPositionChanged();
    }

    public void clearMovementRequest() {
        requestedDirection = null;
    }

    @Override
    public void update(double deltaTime) {
        validateDeltaTime(deltaTime);
        invulnerabilityTimer -= deltaTime;
        if (invulnerabilityTimer <= EPSILON) {
            invulnerabilityTimer = 0.0;
        }
    }

    public boolean takeDamage(DamageActivation activation, GameWorld world) {
        Objects.requireNonNull(activation, "activation");

        if (world.getGameState() != GameState.PLAYING
                || lives == 0
                || respawning
                || isInvulnerable()
                || !activation.markDamageApplied()) {
            return false;
        }

        lives--;
        clearMovementRequest();
        distanceUntilNextStep = 0.0;

        if (lives == 0) {
            world.onLose();
        } else {
            respawning = true;
            tryRespawn(world);
        }

        return true;
    }

    public void tryRespawn(GameWorld world) {
        if (respawning && world.getGameState() == GameState.PLAYING) {
            world.findRespawnTile(spawn).ifPresent(tile -> {
                position = tile;
                respawning = false;
                invulnerabilityTimer = INVULNERABILITY_SECONDS;
                world.onPlayerRespawned();
            });
        }
    }

    public boolean selectBomb(BombType type) {
        Objects.requireNonNull(type, "type");

        if (type == BombType.REMOTE && !remoteUnlocked) {
            return false;
        }

        selectedBombType = type;
        return true;
    }

    public boolean placeBomb(GameWorld world) {
        if (world.getGameState() != GameState.PLAYING
                || !world.getCurrentMap().isWalkable(position)
                || world.getEntitiesAt(position).stream().anyMatch(Bomb.class::isInstance)
                || !reserveBombCapacity()) {
            return false;
        }

        Bomb bomb = switch (selectedBombType) {
            case NORMAL -> new NormalBomb(position, this);
            case PUMPED -> new PumpedBomb(position, this);
            case REMOTE -> new RemoteBomb(position, this);
        };

        world.addEntity(bomb);
        return true;
    }

    public void detonateRemoteBombs(GameWorld world) {
        if (world.getGameState() != GameState.PLAYING || !remoteUnlocked) {
            return;
        }

        for (GameEntity entity : world.getEntities()) {
            if (entity instanceof RemoteBomb bomb
                    && bomb.isActive()
                    && bomb.getOwner() == this) {
                bomb.trigger();
            }
        }
    }

    public boolean canPlaceBomb() {
        return lives > 0 && !respawning && activeBombs < bombCapacity;
    }

    public boolean reserveBombCapacity() {
        if (!canPlaceBomb()) {
            return false;
        }

        activeBombs++;
        return true;
    }

    // dipanggil setelah bom meledak
    public void releaseBombCapacity() {
        activeBombs = Math.max(0, activeBombs - 1);
    }

    public void increaseBombCapacity() {
        bombCapacity = Math.min(MAX_BOMB_CAPACITY, bombCapacity + 1);
    }

    public void increaseBlastRange() {
        blastRange = Math.min(MAX_BLAST_RANGE, blastRange + 1);
    }

    public void increaseSpeed() {
        speed = Math.min(BASE_SPEED * 2.0, speed + BASE_SPEED * 0.5);
    }

    public void unlockRemote() {
        remoteUnlocked = true;
    }

    public void addLife() {
        if (lives > 0) {
            lives = Math.min(MAX_LIVES, lives + 1);
        }
    }

    private static void validateDeltaTime(double deltaTime) {
        if (!Double.isFinite(deltaTime) || deltaTime < 0.0) {
            throw new IllegalArgumentException(
                    "deltaTime terbatas dan nonnegatif");
        }
    }

    public Position getPosition() { return position; }
    public Direction getDirection() { return direction; }
    public int getLives() { return lives; }
    public int getBombCapacity() { return bombCapacity; }
    public int getActiveBombs() { return activeBombs; }
    public int getBlastRange() { return blastRange; }
    public double getSpeed() { return speed; }
    public BombType getSelectedBombType() { return selectedBombType; }
    public boolean isRemoteUnlocked() { return remoteUnlocked; }
    public boolean isRespawning() { return respawning; }

    public boolean isInvulnerable() {
        return invulnerabilityTimer > 0.0;
    }
}
