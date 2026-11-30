package nangorblast.core;

import nangorblast.map.Map;
import nangorblast.player.Player;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Pusat state permainan (F00.1). Restart = membangun ulang lewat initialize().
 * Semua perubahan state hanya dilakukan dari thread GameLoop.
 */
public class GameWorld implements Updatable {
    public static final double GAME_DURATION = 300.0;

    private final Path mapPath;
    private Map currentMap;
    private Player player;
    private Score score = new Score();
    private double timer;
    private GameState gameState = GameState.MENU;

    // TODO(P2/P3): pecah jadi List<Enemy> enemies, List<Bomb> bombs,
    //              List<Explosion> explosions, List<Block> blocks, List<PowerUp> powerUps
    //              (sesuai diagram). Sementara semua yang Updatable ditaruh di sini.
    private final List<Updatable> entities = new ArrayList<>();

    public GameWorld(Path mapPath) {
        this.mapPath = mapPath;
    }

    /** F00: bangun dunia dari nol. */
    public void initialize() {
        try {
            // TODO(P4): ganti dengan MapLoader + MapValidator (InvalidMapException).
            currentMap = Map.loadFromFile(mapPath);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal memuat map: " + mapPath, e);
        }
        player = new Player(currentMap.getPlayerSpawn());
        score = new Score();
        entities.clear();
        timer = GAME_DURATION;
        gameState = GameState.PLAYING;
    }

    /** Restart bersih: bangun ulang semuanya, bukan mereset field satu per satu. */
    public void restart() {
        initialize();
    }

    @Override
    public void update(double deltaTime) {
        if (gameState != GameState.PLAYING) {
            return;
        }
        updateTimer(deltaTime);
        currentMap.update(deltaTime);
        player.update(deltaTime);
        for (Updatable entity : entities) {
            entity.update(deltaTime);
        }
    }

    public void updateTimer(double deltaTime) {
        timer = Math.max(0.0, timer - deltaTime);
    }

    public int getRemainingSeconds() {
        return (int) Math.ceil(timer);
    }

    public void onWin() {
        score.applyWinBonus(player.getLives(), getRemainingSeconds());
        gameState = GameState.WIN;
    }

    public void onLose() {
        gameState = GameState.LOSE;
    }

    // TODO(P2/P3): addBomb, addExplosion, addEnemy, isOccupied(Position),
    //              findNearestFreeTile(Position), onEnemyDefeated(Enemy), dst.

    public Map getCurrentMap() { return currentMap; }
    public Player getPlayer() { return player; }
    public Score getScore() { return score; }
    public GameState getGameState() { return gameState; }
    public void setGameState(GameState state) { this.gameState = state; }
}
