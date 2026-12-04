package nangorblast.enemy;

import java.util.ArrayList;
import java.util.List;

import nangorblast.core.Direction;
import nangorblast.core.GameWorld;
import nangorblast.core.Position;
import nangorblast.enemy.boss.Leviathan;
import nangorblast.enemy.normal.ChaseEnemy;
import nangorblast.enemy.normal.PatrolEnemy;
import nangorblast.map.Map;

/**
 * Factory pembuat seluruh musuh dari metadata spawn Map (F00.2 poin 2-4).
 * 5 Normal Enemy: spawn ke-1, 3, 5 = Patrol Enemy; ke-2, 4 = Chase Enemy.
 * Boss: Leviathan (Map Type B: Blue Resort).
 */
public final class EnemyFactory {
    /** Panjang maksimum jalur patrol ke tiap sisi dari titik spawn. */
    private static final int PATROL_REACH = 3;

    private EnemyFactory() {
    }

    public static List<Enemy> createAll(GameWorld world, Map map) {
        List<Enemy> enemies = new ArrayList<>();
        List<Position> spawns = map.getEnemySpawns();
        for (int i = 0; i < spawns.size(); i++) {
            Position spawn = spawns.get(i);
            List<Position> path = buildPatrolPath(map, spawn);
            if (i % 2 == 0) {
                enemies.add(new PatrolEnemy(world, spawn, path));
            } else {
                enemies.add(new ChaseEnemy(world, spawn, path));
            }
        }
        if (map.getBossSpawn() != null) {
            enemies.add(new Leviathan(world, map.getBossSpawn()));
        }
        return enemies;
    }

    /**
     * Jalur patrol bolak-balik pada garis lurus (horizontal atau vertikal, pilih yang
     * lebih panjang) melewati titik spawn. Contoh A-B-C-D menjadi siklus A,B,C,D,C,B.
     */
    public static List<Position> buildPatrolPath(Map map, Position spawn) {
        List<Position> horizontal = straightRun(map, spawn, Direction.LEFT, Direction.RIGHT);
        List<Position> vertical = straightRun(map, spawn, Direction.UP, Direction.DOWN);
        List<Position> line = horizontal.size() >= vertical.size() ? horizontal : vertical;

        List<Position> cycle = new ArrayList<>(line);
        for (int i = line.size() - 2; i >= 1; i--) {
            cycle.add(line.get(i));
        }
        return cycle;
    }

    private static List<Position> straightRun(Map map, Position spawn, Direction back, Direction forward) {
        List<Position> before = new ArrayList<>();
        Position cursor = spawn;
        for (int i = 0; i < PATROL_REACH; i++) {
            cursor = cursor.translate(back);
            if (!isPatrolTile(map, cursor)) {
                break;
            }
            before.add(0, cursor);
        }

        List<Position> line = new ArrayList<>(before);
        line.add(spawn);
        cursor = spawn;
        for (int i = 0; i < PATROL_REACH; i++) {
            cursor = cursor.translate(forward);
            if (!isPatrolTile(map, cursor)) {
                break;
            }
            line.add(cursor);
        }
        return line;
    }

    /** Tile patrol: walkable di awal permainan dan tidak terlalu dekat spawn Player / Boss. */
    private static boolean isPatrolTile(Map map, Position tile) {
        return map.isInside(tile)
                && map.isWalkable(tile)
                && EnemyPathfinder.manhattan(tile, map.getPlayerSpawn()) > 1
                && (map.getBossSpawn() == null || !tile.equals(map.getBossSpawn()));
    }
}
