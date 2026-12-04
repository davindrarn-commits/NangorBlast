package nangorblast.enemy.boss.attack;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.map.Map;

/**
 * Bubble Attack (projectile): gelembung ditembakkan menuju posisi Player saat Warning
 * dimulai, bergerak horizontal lalu vertikal, berhenti saat mengenai Block atau target.
 * Durasi 0,75 detik. Fase 2: 2 gelembung ke 2 target berbeda.
 *
 * Selama serangan aktif, hanya tile tempat gelembung berada yang berbahaya.
 */
public class BubbleAttack extends AttackPattern {
    /** Jalur tiap gelembung pada aktivasi terakhir (dikunci saat Warning). */
    private final List<List<Position>> bubblePaths = new ArrayList<>();

    public BubbleAttack() {
        super(AttackType.BUBBLE_ATTACK, 0.75, 0.75, false);
    }

    @Override
    public List<Position> computeTargetTiles(AttackContext ctx) {
        bubblePaths.clear();
        Map map = ctx.getMap();
        Position origin = ctx.getBoss().getPosition();
        Position target = ctx.getTarget();

        bubblePaths.add(projectilePath(map, origin, target, true));
        if (ctx.isPhaseTwo()) {
            Position second = pickSecondTarget(ctx);
            // Bila tidak ada target kedua, gelembung kedua lewat jalur vertikal-dulu.
            bubblePaths.add(second != null
                    ? projectilePath(map, origin, second, true)
                    : projectilePath(map, origin, target, false));
        }

        Set<Position> all = new LinkedHashSet<>();
        bubblePaths.forEach(all::addAll);
        return new ArrayList<>(all);
    }

    @Override
    public List<Position> getActiveTiles(List<Position> lockedTiles, double elapsed, double activeDuration) {
        List<Position> current = new ArrayList<>();
        double progress = activeDuration <= 0.0 ? 1.0 : Math.min(1.0, elapsed / activeDuration);
        for (List<Position> path : bubblePaths) {
            if (path.isEmpty()) {
                continue;
            }
            int index = Math.min(path.size() - 1, (int) (progress * path.size()));
            current.add(path.get(index));
        }
        return current;
    }

    /** Target kedua: tile tetangga Player (acak) yang tidak terhalang. */
    private Position pickSecondTarget(AttackContext ctx) {
        List<Position> options = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            Position tile = ctx.getTarget().translate(dir);
            if (!isBlocking(ctx.getMap(), tile) && !tile.equals(ctx.getBoss().getPosition())) {
                options.add(tile);
            }
        }
        if (options.isEmpty()) {
            return null;
        }
        return options.get(ctx.getRandom().nextInt(options.size()));
    }

    private static List<Position> projectilePath(Map map, Position from, Position to, boolean horizontalFirst) {
        List<Position> path = new ArrayList<>();
        Position cursor = from;
        int guard = map.getWidth() + map.getHeight();
        while (!cursor.equals(to) && guard-- > 0) {
            Direction step = nextDirection(cursor, to, horizontalFirst);
            Position next = cursor.translate(step);
            if (isBlocking(map, next)) {
                break;
            }
            path.add(next);
            cursor = next;
        }
        return path;
    }

    private static Direction nextDirection(Position from, Position to, boolean horizontalFirst) {
        boolean moveHorizontal = horizontalFirst ? from.x() != to.x() : from.y() == to.y();
        if (moveHorizontal) {
            return to.x() > from.x() ? Direction.RIGHT : Direction.LEFT;
        }
        return to.y() > from.y() ? Direction.DOWN : Direction.UP;
    }
}
