package nangorblast.core;

import nangorblast.map.Map;
import nangorblast.player.Player;

import java.nio.file.Path;
import java.util.List;

/**
 * Pusat state permainan (F00.1). Restart = membangun ulang lewat initialize().
 *
 * ATURAN: semua perubahan state hanya dari thread GameLoop. Modul lain
 * (Player, Bomb, Enemy, ...) berinteraksi dengan dunia lewat method publik di sini.
 */
public class GameWorld implements Updatable {
    public static final double GAME_DURATION = 300.0;
    private static final char EXIT_SYMBOL = 'X';

    private final Path mapPath;
    private Map currentMap;
    private Player player;
    private Score score = new Score();
    private double timer;
    private GameState gameState = GameState.MENU;

    // TODO(P2/P3/P4): pecah menjadi EntityList<Enemy>, EntityList<Bomb>,
    //   EntityList<Explosion>, EntityList<Block>, EntityList<PowerUp> saat kelasnya tersedia.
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
        // TODO(P4): ganti inisialisasi stub ini dengan pemuatan & validasi map dari mapPath
        //           (lempar IllegalStateException jika map tidak valid sesuai F00.3).
        currentMap = new Map();

        player = new Player(currentMap.getPlayerSpawn());
        score = new Score();
        entities.clear();
        timer = GAME_DURATION;
        gameState = GameState.PLAYING;
        // TODO(P2/P3/P4): inisialisasi Block, Enemy, Boss, dan PowerUp ke dalam world.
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
        currentMap.update(deltaTime);
        player.update(deltaTime);
        entities.updateAll(deltaTime);

        updateInteractions();
        entities.removeInactive();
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
        return currentMap.getSymbol(player.getPosition()) == EXIT_SYMBOL;
    }

    /** TODO(P3): kembalikan true bila seluruh Enemy & Boss sudah dikalahkan (F09.4). */
    public boolean allBossesDefeated() {
        return false;
    }

    // ------------------------------------------------------------ untuk P2/P3/P4

    /** Mendaftarkan entitas dunia (Bomb, Explosion, Enemy, Block, PowerUp). */
    public void addEntity(GameEntity entity) {
        entities.add(entity);
    }

    /** Tambah skor (nilai berasal dari scoreValue Enemy/Boss). */
    public void addScore(int points) {
        score.addPoints(points);
    }

    /** Cek apakah tile ditempati Player atau entitas aktif lain. */
    public boolean isOccupied(Position position) {
        return player.getPosition().equals(position) || !entities.findAt(position).isEmpty();
    }

    /** Entitas aktif di tile tertentu. */
    public List<GameEntity> getEntitiesAt(Position position) {
        return entities.findAt(position);
    }

    private void updateInteractions() {
        // TODO(P2/P3/P4): panggil resolusi interaksi antar entitas di sini setelah kelasnya dibuat.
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