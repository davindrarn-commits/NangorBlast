package nangorblast.enemy.boss.attack;

import java.util.ArrayList;
import java.util.List;

import nangorblast.core.Position;

/**
 * Tail Splash: menyerang 8 tile di sekeliling Leviathan (termasuk diagonal).
 * Durasi 1 detik (fase 2: 0,5 detik). Leviathan rentan setelahnya.
 */
public class TailSplash extends AttackPattern {
    /** Hanya dipakai bila Player cukup dekat (jarak Chebyshev). */
    private static final int USE_RANGE = 2;

    public TailSplash() {
        super(AttackType.TAIL_SPLASH, 1.0, 0.5, true);
    }

    @Override
    public boolean canUse(AttackContext ctx) {
        Position boss = ctx.getBoss().getPosition();
        Position target = ctx.getTarget();
        int chebyshev = Math.max(Math.abs(boss.x() - target.x()), Math.abs(boss.y() - target.y()));
        return chebyshev <= USE_RANGE;
    }

    @Override
    public List<Position> computeTargetTiles(AttackContext ctx) {
        Position center = ctx.getBoss().getPosition();
        List<Position> tiles = new ArrayList<>();
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }
                Position tile = new Position(center.x() + dx, center.y() + dy);
                if (!isBlocking(ctx.getMap(), tile)) {
                    tiles.add(tile);
                }
            }
        }
        return tiles;
    }
}
