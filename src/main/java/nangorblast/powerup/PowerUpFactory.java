package nangorblast.powerup;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Optional;
import java.util.random.RandomGenerator;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.map.Map;
import nangorblast.powerup.types.BombUp;
import nangorblast.powerup.types.FireUp;
import nangorblast.powerup.types.Heart;
import nangorblast.powerup.types.RemoteDetonator;
import nangorblast.powerup.types.SpeedUp;

/**
 * Factory Power-Up (F06.3).
 * - Peluang drop 30% sudah diundi DestructibleBlock; factory hanya memilih jenisnya
 *   secara acak dari seluruh jenis (poin 7-8).
 * - Menyediakan satu Remote Detonator yang dijamin bisa diambil Player (poin 9).
 */
public final class PowerUpFactory {
    /** Jarak (langkah) ideal Remote Detonator dari spawn Player. */
    private static final int GUARANTEED_REMOTE_DISTANCE = 5;

    private PowerUpFactory() {
    }

    public static PowerUp create(PowerUpType type, Position position) {
        return switch (type) {
            case BOMB_UP -> new BombUp(position);
            case FIRE_UP -> new FireUp(position);
            case SPEED_UP -> new SpeedUp(position);
            case REMOTE_DETONATOR -> new RemoteDetonator(position);
            case HEART -> new Heart(position);
        };
    }

    /** Pilih tepat satu jenis Power-Up secara acak (dipanggil setelah drop dipastikan terjadi). */
    public static PowerUp createRandom(Position position, RandomGenerator random) {
        PowerUpType[] types = PowerUpType.values();
        return create(types[random.nextInt(types.length)], position);
    }

    /**
     * Tile lantai biasa yang PASTI terjangkau dari spawn Player tanpa menghancurkan block
     * dan tanpa membuka Gate, dengan jarak sedekat mungkin ke 5 langkah.
     */
    public static Optional<Position> findGuaranteedRemoteTile(Map map) {
        Position start = map.getPlayerSpawn();
        HashMap<Position, Integer> distance = new HashMap<>();
        ArrayDeque<Position> queue = new ArrayDeque<>();
        distance.put(start, 0);
        queue.add(start);

        Position best = null;
        int bestScore = Integer.MAX_VALUE;
        while (!queue.isEmpty()) {
            Position current = queue.removeFirst();
            int d = distance.get(current);
            if (d > 0 && map.getSymbol(current) == '.') {
                int score = Math.abs(d - GUARANTEED_REMOTE_DISTANCE);
                if (score < bestScore) {
                    bestScore = score;
                    best = current;
                }
            }
            for (Direction dir : Direction.values()) {
                Position next = current.translate(dir);
                if (!distance.containsKey(next) && map.isWalkable(next)) {
                    distance.put(next, d + 1);
                    queue.addLast(next);
                }
            }
        }
        return Optional.ofNullable(best);
    }
}
