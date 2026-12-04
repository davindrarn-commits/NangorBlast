package nangorblast.enemy.boss.attack;

import java.util.ArrayList;
import java.util.List;

import nangorblast.core.Direction;
import nangorblast.core.Position;

/**
 * Angler Smash: garis lurus 3 tile di depan arah hadap Leviathan (fase 2: 4 tile).
 * Durasi 1 detik. Berhenti saat mengenai Block.
 */
public class AnglerSmash extends AttackPattern {
    private static final int RANGE = 3;
    private static final int PHASE_TWO_RANGE = 4;

    public AnglerSmash() {
        super(AttackType.ANGLER_SMASH, 1.0, 1.0, false);
    }

    public static int getRange(int phase) {
        return phase >= 2 ? PHASE_TWO_RANGE : RANGE;
    }

    /** Dipakai bila Player sebaris/sekolom dengan boss dan masih dalam jangkauan. */
    @Override
    public boolean canUse(AttackContext ctx) {
        Position boss = ctx.getBoss().getPosition();
        Position target = ctx.getTarget();
        boolean aligned = boss.x() == target.x() || boss.y() == target.y();
        int distance = Math.abs(boss.x() - target.x()) + Math.abs(boss.y() - target.y());
        return aligned && distance > 0 && distance <= getRange(ctx.getPhase());
    }

    @Override
    public List<Position> computeTargetTiles(AttackContext ctx) {
        Direction facing = ctx.getBoss().getDirection();
        List<Position> tiles = new ArrayList<>();
        Position tile = ctx.getBoss().getPosition();
        for (int i = 0; i < getRange(ctx.getPhase()); i++) {
            tile = tile.translate(facing);
            if (isBlocking(ctx.getMap(), tile)) {
                break;
            }
            tiles.add(tile);
        }
        return tiles;
    }
}
