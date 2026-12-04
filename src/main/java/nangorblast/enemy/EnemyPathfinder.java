package nangorblast.enemy;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Optional;
import java.util.function.Predicate;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.map.Map;

/**
 * Pencarian jalur terpendek (BFS) di grid 4 arah untuk enemy.
 * Map hanya 14 x 10 tile, jadi BFS tiap langkah cukup murah.
 */
public final class EnemyPathfinder {
    private EnemyPathfinder() {
    }

    /**
     * Arah langkah pertama dari {@code from} menuju {@code target}.
     * Tile tujuan selalu boleh dimasuki bila walkable (mis. tile tempat Player berdiri).
     *
     * @param passable syarat tile perantara boleh dilewati
     * @return kosong bila tidak ada jalur
     */
    public static Optional<Direction> nextStep(Map map, Position from, Position target,
                                               Predicate<Position> passable) {
        if (from.equals(target) || !map.isInside(target) || !map.isWalkable(target)) {
            return Optional.empty();
        }

        ArrayDeque<Position> queue = new ArrayDeque<>();
        // Untuk tiap tile yang dikunjungi, simpan arah langkah PERTAMA dari "from".
        HashMap<Position, Direction> firstStep = new HashMap<>();
        queue.addLast(from);
        firstStep.put(from, null);

        while (!queue.isEmpty()) {
            Position current = queue.removeFirst();
            for (Direction dir : Direction.values()) {
                Position next = current.translate(dir);
                if (firstStep.containsKey(next) || !map.isInside(next)) {
                    continue;
                }
                boolean isTarget = next.equals(target);
                if (!isTarget && !passable.test(next)) {
                    continue;
                }
                Direction first = current.equals(from) ? dir : firstStep.get(current);
                if (isTarget) {
                    return Optional.of(first);
                }
                firstStep.put(next, first);
                queue.addLast(next);
            }
        }
        return Optional.empty();
    }

    /** Jarak Manhattan antar dua tile. */
    public static int manhattan(Position a, Position b) {
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y());
    }
}
