package nangorblast.enemy.normal;

import java.util.List;

import nangorblast.core.GameWorld;
import nangorblast.core.Position;

/** Patrol Enemy: selalu bergerak mengikuti jalur patrol (F05.2 poin 1). */
public class PatrolEnemy extends NormalEnemy {
    public static final double PATROL_SPEED = 0.9; // tile per detik

    public PatrolEnemy(GameWorld world, Position position, List<Position> patrolPath) {
        super(world, position, PATROL_SPEED, patrolPath);
    }

    @Override
    protected void onUpdate(double deltaTime) {
        patrol(deltaTime);
    }

    @Override
    public char getSymbol() {
        return 'E';
    }
}
