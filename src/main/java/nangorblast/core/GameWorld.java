package nangorblast.core;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.random.RandomGenerator;

import nangorblast.bomb.Bomb;
import nangorblast.bomb.Explosion;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.EnemyFactory;
import nangorblast.enemy.boss.Boss;
import nangorblast.map.Map;
import nangorblast.player.Player;
import nangorblast.powerup.PowerUp;
import nangorblast.powerup.PowerUpFactory;
import nangorblast.powerup.PowerUpType;

/**
 * Pusat state permainan (F00.1). Restart = membangun ulang lewat initialize().
 *
 * ATURAN: semua perubahan state hanya dari thread GameLoop. Modul lain
 * (Player, Bomb, Enemy, ...) berinteraksi dengan dunia lewat method publik di sini.
 */
public class GameWorld implements Updatable {
    public static final double GAME_DURATION = 300.0;

    private final Path mapPath;
    private final RandomGenerator random = new Random();
    private Map currentMap;
    private Player player;
    private Score score = new Score();
    private double timer;
    private GameState gameState = GameState.MENU;

    private final EntityList<GameEntity> entities = new EntityList<>();

    public GameWorld(Path mapPath) {
        this.mapPath = mapPath;
    }

    // ------------------------------------------------------------ siklus hidup

    /**
     * F00: bangun dunia dari nol.
     * @throws IllegalStateException bila map tidak dapat dimuat / tidak valid.
     */
    public void initialize() {
        try {
            currentMap = Map.loadFromFile(mapPath);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal memuat map: " + mapPath + ": " + e.getMessage(), e);
        }

        player = new Player(currentMap.getPlayerSpawn());
        score = new Score();
        entities.clear();
        timer = GAME_DURATION;
        gameState = GameState.PLAYING;

        // Spawn 5 Normal Enemy + Boss Leviathan
        for (Enemy enemy : EnemyFactory.createAll(this, currentMap)) {
            entities.add(enemy);
        }

        // Spawn 1 Remote Detonator yang dijamin terjangkau (F06.3)
        PowerUpFactory.findGuaranteedRemoteTile(currentMap)
                .ifPresent(pos -> entities.add(PowerUpFactory.create(PowerUpType.REMOTE_DETONATOR, pos)));

        refreshMapOccupancy();
    }

    /** F00.4: Restart mengembalikan seluruh state permainan ke kondisi awal. */
    public void restart() {
        initialize();
    }

    @Override
    public void update(double deltaTime) {
        if (gameState != GameState.PLAYING) {
            return;
        }
        updateTimer(deltaTime);
        refreshMapOccupancy();
        currentMap.update(deltaTime);
        player.update(deltaTime);
        player.updateMovement(deltaTime, this);
        entities.updateAll(deltaTime);
        refreshMapOccupancy();
        currentMap.update(0.0);

        updateInteractions();
        entities.removeInactive();
        player.tryRespawn(this);
        refreshMapOccupancy();
        currentMap.update(0.0);
    }

    public void updateTimer(double deltaTime) {
        timer = Math.max(0.0, timer - deltaTime);
    }

    public int getRemainingSeconds() {
        return (int) Math.ceil(timer);
    }

    // ------------------------------------------------------------ akhir permainan

    public void onWin() {
        if (gameState != GameState.PLAYING) {
            return;
        }
        score.applyWinBonus(player.getLives(), getRemainingSeconds());
        gameState = GameState.WIN;
    }

    public void onLose() {
        if (gameState != GameState.PLAYING) {
            return;
        }
        gameState = GameState.LOSE;
    }

    /** Player berdiri di tile Exit. */
    public boolean isPlayerOnExit() {
        return !player.isRespawning()
                && player.getPosition().equals(currentMap.getExitPosition());
    }

    /** Mengembalikan true bila seluruh Normal Enemy & Boss sudah dikalahkan (F09.4). */
    public boolean allBossesDefeated() {
        return entities.snapshot().stream()
                .noneMatch(entity -> entity instanceof Enemy && entity.isActive());
    }

    // ------------------------------------------------------------ untuk P2/P3/P4

    /** Mendaftarkan entitas dinamis dunia. */
    public void addEntity(GameEntity entity) {
        entities.add(entity);
        refreshMapOccupancy();
        currentMap.update(0.0);
    }

    /** Tambah skor (nilai berasal dari scoreValue Enemy/Boss). */
    public void addScore(int points) {
        score.addPoints(points);
    }

    /** Cek apakah tile ditempati Player atau entitas aktif lain. */
    public boolean isOccupied(Position position) {
        boolean occupiedByPlayer = player.getLives() > 0
                && !player.isRespawning()
                && player.getPosition().equals(position);
        return occupiedByPlayer || !getEntitiesAt(position).isEmpty();
    }

    /** Entitas aktif di tile tertentu. */
    public List<GameEntity> getEntitiesAt(Position position) {
        return entities.findAt(position);
    }

    /** Cek apakah Player dapat memasuki tile tertentu. */
    public boolean canPlayerEnter(Position position) {
        return currentMap.isWalkable(position)
            && getEntitiesAt(position).stream()
                    .noneMatch(GameEntity::blocksPlayerMovement);
    }

    /** Cari tile respawn terdekat. */
    public Optional<Position> findRespawnTile(Position spawn) {
        Position nearest = null;
        int nearestDistance = Integer.MAX_VALUE;

        for (int y = 0; y < currentMap.getHeight(); y++) {
            for (int x = 0; x < currentMap.getWidth(); x++) {
                Position candidate = new Position(x, y);
                int distance = Math.abs(x - spawn.x()) + Math.abs(y - spawn.y());

                if (distance < nearestDistance
                        && currentMap.isWalkable(candidate)
                        && getEntitiesAt(candidate).isEmpty()) {
                    nearest = candidate;
                    nearestDistance = distance;
                }
            }
        }

        return Optional.ofNullable(nearest);
    }

    public void onPlayerPositionChanged() {
        refreshMapOccupancy();
        currentMap.onPlayerEnteredTile(player.getPosition());
        currentMap.update(0.0);
    }

    public void onPlayerRespawned() {
        refreshMapOccupancy();
        currentMap.onPlayerRespawned(player.getPosition());
        currentMap.update(0.0);
    }

    private void refreshMapOccupancy() {
        Set<Position> positions = new HashSet<>();
        if (player.getLives() > 0 && !player.isRespawning()) {
            positions.add(player.getPosition());
        }
        // Sertakan Enemy/Boss dan Bomb aktif sebagai penghuni Gate; bukan Power-Up atau Explosion.
        for (GameEntity entity : entities.snapshot()) {
            if (!entity.isActive()) {
                continue;
            }
            if (entity instanceof Bomb || entity instanceof Enemy) {
                positions.add(entity.getPosition());
            }
        }
        currentMap.setOccupiedPositions(positions);
    }

    private void updateInteractions() {
        List<Bomb> bombs = new ArrayList<>();
        List<Explosion> explosions = new ArrayList<>();
        List<Enemy> enemies = new ArrayList<>();
        List<PowerUp> powerUps = new ArrayList<>();

        for (GameEntity entity : entities.snapshot()) {
            if (!entity.isActive()) {
                continue;
            }
            if (entity instanceof Bomb bomb) {
                bombs.add(bomb);
            } else if (entity instanceof Explosion explosion) {
                explosions.add(explosion);
            } else if (entity instanceof Enemy enemy) {
                enemies.add(enemy);
            } else if (entity instanceof PowerUp powerUp) {
                powerUps.add(powerUp);
            }
        }

        ArrayDeque<Bomb> pending = new ArrayDeque<>();

        for (Bomb bomb : bombs) {
            if (explosions.stream().anyMatch(blast -> blast.hits(bomb.getPosition()))) {
                bomb.trigger();
            }

            if (bomb.isReadyToDetonate()) {
                pending.addLast(bomb);
            }
        }

        // Bom ikut meledak bila terkena ledakan bom lain.
        while (!pending.isEmpty()) {
            Bomb bomb = pending.removeFirst();
            Explosion explosion = bomb.detonate();
            if (explosion == null) {
                continue;
            }

            explosion.calculateAffectedTiles(currentMap);
            explosions.add(explosion);
            addEntity(explosion);

            for (Bomb other : bombs) {
                if (other.isActive()
                        && !other.isReadyToDetonate()
                        && explosion.hits(other.getPosition())) {
                    other.trigger();
                    pending.addLast(other);
                }
            }
        }

        // Munculkan Power-Up dari DestructibleBlock yang baru hancur
        for (Position dropPos : currentMap.collectPowerUpDrops()) {
            addEntity(PowerUpFactory.createRandom(dropPos, random));
        }

        // Efek ledakan ke Player, Normal Enemy, dan Boss
        for (Explosion explosion : explosions) {
            if (explosion.hits(player.getPosition())) {
                player.takeDamage(explosion.getDamageActivation(), this);
            }
            for (Enemy enemy : enemies) {
                if (enemy.isActive() && explosion.hits(enemy.getPosition())) {
                    int damage = (enemy instanceof Boss) ? explosion.getBossDamage() : 1;
                    if (enemy.takeHit(explosion, damage) && enemy.isDefeated()) {
                        addScore(enemy.getScoreValue());
                    }
                }
            }
        }

        // Kontak Player dengan Enemy/Boss dan pengambilan Power-Up
        if (player.getLives() > 0 && !player.isRespawning()) {
            Position playerPos = player.getPosition();
            for (Enemy enemy : enemies) {
                if (enemy.isActive() && enemy.getPosition().equals(playerPos)) {
                    enemy.onContact(player);
                }
            }
            for (PowerUp powerUp : powerUps) {
                if (powerUp.isActive() && powerUp.getPosition().equals(playerPos)) {
                    powerUp.collect(player);
                }
            }
        }
    }

    // ------------------------------------------------------------ akses (dibaca Renderer)

    public Path getMapPath() { return mapPath; }
    public Map getCurrentMap() { return currentMap; }
    public Player getPlayer() { return player; }
    public Score getScore() { return score; }
    public GameState getGameState() { return gameState; }
    public void setGameState(GameState state) { this.gameState = state; }
    public List<GameEntity> getEntities() { return entities.snapshot(); }
}