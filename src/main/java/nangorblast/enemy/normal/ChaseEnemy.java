package nangorblast.enemy.normal;

import java.util.List;

import nangorblast.core.GameWorld;
import nangorblast.core.Position;
import nangorblast.enemy.EnemyPathfinder;
import nangorblast.player.Player;

/**
 * Chase Enemy (F05.2 poin 2-5).
 * PATROL: mengikuti jalur patrol selama Player di luar jarak deteksi.
 * CHASE : Player dalam jarak 3 tile -> mengejar Player lewat jalur terpendek.
 * Saat Player keluar jarak deteksi -> kembali ke jalur patrol, lalu lanjut patroli.
 */
public class ChaseEnemy extends NormalEnemy {
    public static final int DETECTION_RANGE = 3;
    public static final double CHASE_SPEED = 1.25; // tile per detik

    private ChaseState state = ChaseState.PATROL;
    private boolean returningToPatrol;

    public ChaseEnemy(GameWorld world, Position position, List<Position> patrolPath) {
        super(world, position, CHASE_SPEED, patrolPath);
    }

    @Override
    protected void onUpdate(double deltaTime) {
        Player target = world.getPlayer();

        if (isPlayerInRange(target)) {
            if (state != ChaseState.CHASE) {
                state = ChaseState.CHASE;
            }
            returningToPatrol = false;
            chase(target, deltaTime);
            return;
        }

        if (state == ChaseState.CHASE) {
            state = ChaseState.PATROL;
            returningToPatrol = true;
        }
        if (returningToPatrol) {
            returnToPatrol(deltaTime);
        } else {
            patrol(deltaTime);
        }
    }

    private boolean isPlayerInRange(Player target) {
        return target != null
                && target.getLives() > 0
                && !target.isRespawning()
                && EnemyPathfinder.manhattan(position, target.getPosition()) <= DETECTION_RANGE;
    }

    private void chase(Player target, double deltaTime) {
        moveTowards(target.getPosition(), deltaTime);
    }

    private void returnToPatrol(double deltaTime) {
        if (isOnPatrolPath()) {
            returningToPatrol = false;
            resyncPatrolIndex();
            patrol(deltaTime);
            return;
        }
        Position target = nearestPatrolPoint();
        if (EnemyPathfinder.nextStep(world.getCurrentMap(), position, target, this::canPathThrough).isEmpty()) {
            patrol(deltaTime);
            return;
        }
        moveTowards(target, deltaTime);
    }

    public ChaseState getState() {
        return state;
    }

    @Override
    public char getSymbol() {
        return state == ChaseState.CHASE ? 'e' : 'E';
    }
}
