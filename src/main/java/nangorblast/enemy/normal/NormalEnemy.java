package nangorblast.enemy.normal;

import java.util.List;

import nangorblast.core.GameWorld;
import nangorblast.core.Position;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.EnemyPathfinder;

/**
 * Normal Enemy (F05.2): 1 nyawa, berjalan mengikuti jalur patrol.
 * Jalur patrol berupa daftar tile yang dilalui berurutan lalu berulang (siklik).
 */
public abstract class NormalEnemy extends Enemy {
    public static final int NORMAL_HEALTH = 1;
    public static final int SCORE_VALUE = 100;

    protected final List<Position> patrolPath;
    protected int patrolIndex;

    protected NormalEnemy(GameWorld world, Position position, double speed, List<Position> patrolPath) {
        super(world, position, NORMAL_HEALTH, speed, SCORE_VALUE);
        if (patrolPath == null || patrolPath.isEmpty()) {
            this.patrolPath = List.of(position); // tidak punya jalur: diam di spawn
        } else {
            this.patrolPath = List.copyOf(patrolPath);
        }
        this.patrolIndex = Math.max(0, this.patrolPath.indexOf(nearest(this.patrolPath, position)));
    }

    /** Berjalan ke titik patrol berikutnya; saat sampai, lanjut ke titik selanjutnya. */
	protected void patrol(double deltaTime) {
        int size = patrolPath.size();
        if (size <= 1) {
            return;
        }
        for (int i = 0; i < size; i++) {
            Position target = patrolPath.get(patrolIndex);
            if (position.equals(target)) {
                patrolIndex = (patrolIndex + 1) % size;
                target = patrolPath.get(patrolIndex);
            }
            if (EnemyPathfinder.nextStep(world.getCurrentMap(), position, target, this::canPathThrough).isPresent()) {
                moveTowards(target, deltaTime);
                return;
            }
            patrolIndex = (patrolIndex + 1) % size;
        }
    }

    protected Position nextPatrolPoint() {
        return patrolPath.get((patrolIndex + 1) % patrolPath.size());
    }

    /** Titik pada jalur patrol yang paling dekat dengan posisi sekarang. */
    protected Position nearestPatrolPoint() {
        return nearest(patrolPath, position);
    }

    private static Position nearest(List<Position> path, Position from) {
        Position nearest = path.get(0);
        int best = Integer.MAX_VALUE;
        for (Position point : path) {
            int distance = EnemyPathfinder.manhattan(from, point);
            if (distance < best) {
                best = distance;
                nearest = point;
            }
        }
        return nearest;
    }

    protected boolean isOnPatrolPath() {
        return patrolPath.contains(position);
    }

    private int indexOf(Position point) {
        int index = patrolPath.indexOf(point);
        return Math.max(index, 0);
    }

    protected void resyncPatrolIndex() {
        patrolIndex = indexOf(nearestPatrolPoint());
    }

    public List<Position> getPatrolPath() {
        return patrolPath;
    }
}
