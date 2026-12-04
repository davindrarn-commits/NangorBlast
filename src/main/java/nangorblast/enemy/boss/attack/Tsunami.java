package nangorblast.enemy.boss.attack;

import java.util.ArrayList;
import java.util.List;

import nangorblast.core.Position;
import nangorblast.map.Map;

/**
 * Tsunami: menyerang seluruh tile pada satu baris ATAU kolom yang melewati posisi
 * Player saat Warning dimulai. Durasi 1,5 detik. Fase 2: dua baris/kolom.
 * Leviathan rentan setelahnya. Tile Block tidak ikut diserang.
 */
public class Tsunami extends AttackPattern {
    public Tsunami() {
        super(AttackType.TSUNAMI, 1.5, 1.5, true);
    }

    @Override
    public List<Position> computeTargetTiles(AttackContext ctx) {
        Map map = ctx.getMap();
        Position target = ctx.getTarget();
        boolean horizontal = ctx.getRandom().nextBoolean(); // baris atau kolom

        List<Integer> lines = new ArrayList<>();
        lines.add(horizontal ? target.y() : target.x());
        if (ctx.isPhaseTwo()) {
            int limit = horizontal ? map.getHeight() : map.getWidth();
            int base = lines.get(0);
            int offset = ctx.getRandom().nextBoolean() ? 1 : -1;
            int extra = base + offset;
            if (extra <= 0 || extra >= limit - 1) {
                extra = base - offset; // hindari baris/kolom dinding terluar
            }
            if (extra > 0 && extra < limit - 1) {
                lines.add(extra);
            }
        }

        List<Position> tiles = new ArrayList<>();
        for (int line : lines) {
            int length = horizontal ? map.getWidth() : map.getHeight();
            for (int i = 0; i < length; i++) {
                Position tile = horizontal ? new Position(i, line) : new Position(line, i);
                if (!isBlocking(map, tile) && !tile.equals(ctx.getBoss().getPosition())) {
                    tiles.add(tile);
                }
            }
        }
        return tiles;
    }
}
