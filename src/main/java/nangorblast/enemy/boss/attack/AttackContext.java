package nangorblast.enemy.boss.attack;

import java.util.Objects;
import java.util.random.RandomGenerator;

import nangorblast.core.Position;
import nangorblast.enemy.boss.Boss;
import nangorblast.map.Map;
import nangorblast.player.Player;

/**
 * Data yang dikunci saat Warning dimulai (F05.3.1 poin 5): boss, posisi target
 * (posisi Player saat itu), map, dan fase boss. Arah/target tidak berubah sampai serangan selesai.
 */
public final class AttackContext {
    private final Boss boss;
    private final Player player;
    private final Position target;
    private final Map map;
    private final int phase;
    private final RandomGenerator random;

    public AttackContext(Boss boss, Player player, Position target, Map map, int phase,
                         RandomGenerator random) {
        this.boss = Objects.requireNonNull(boss, "boss");
        this.player = Objects.requireNonNull(player, "player");
        this.target = Objects.requireNonNull(target, "target");
        this.map = Objects.requireNonNull(map, "map");
        this.phase = phase;
        this.random = Objects.requireNonNull(random, "random");
    }

    public Boss getBoss() { return boss; }
    public Player getPlayer() { return player; }
    public Position getTarget() { return target; }
    public Map getMap() { return map; }
    public int getPhase() { return phase; }
    public RandomGenerator getRandom() { return random; }
    public boolean isPhaseTwo() { return phase >= 2; }
}
