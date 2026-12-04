package nangorblast.enemy.boss;

import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;

import nangorblast.core.GameWorld;
import nangorblast.core.Position;
import nangorblast.enemy.boss.attack.AnglerSmash;
import nangorblast.enemy.boss.attack.AttackPattern;
import nangorblast.enemy.boss.attack.BubbleAttack;
import nangorblast.enemy.boss.attack.TailSplash;
import nangorblast.enemy.boss.attack.Tsunami;

/**
 * Leviathan, boss Blue Resort (F05.3.3). 8 health, skor 500.
 * Pola: Tail Splash, Angler Smash, Bubble Attack, Tsunami.
 * Rentan setelah menyelesaikan Tail Splash dan Tsunami.
 */
public class Leviathan extends Boss {
    public static final int MAX_HEALTH = 8;
    public static final int SCORE_VALUE = 500;

    public Leviathan(GameWorld world, Position position) {
        this(world, position, new Random());
    }

    public Leviathan(GameWorld world, Position position, RandomGenerator random) {
        super(world, position, MAX_HEALTH, SCORE_VALUE, random);
    }

    @Override
    protected List<AttackPattern> createAttackPatterns() {
        return List.of(new TailSplash(), new AnglerSmash(), new BubbleAttack(), new Tsunami());
    }

    /** 'B' normal, 'b' saat rentan (bisa dibom). */
    @Override
    public char getSymbol() {
        return isVulnerable() ? 'b' : 'B';
    }
}
