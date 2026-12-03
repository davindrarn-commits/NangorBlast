package nangorblast.map;

import nangorblast.core.Position;

import java.util.Objects;
import java.util.Random;
import java.util.random.RandomGenerator;

public final class DestructibleBlock extends Block {
    public static final double DROP_CHANCE = 0.30;

    private final RandomGenerator random;
    private boolean powerUpDropPending;

    public DestructibleBlock(Position position) {
        this(position, new Random());
    }

    public DestructibleBlock(Position position, RandomGenerator random) {
        super(position);
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public char getSymbol() { return 'D'; }

    @Override
    public void onExplosionHit(boolean canDestroyReinforced) {
        if (!isActive()) {
            return;
        }
        powerUpDropPending = random.nextDouble() < DROP_CHANCE;
        destroy();
    }

    public boolean consumePowerUpDrop() {
        if (isActive() || !powerUpDropPending) {
            return false;
        }
        powerUpDropPending = false;
        return true;
    }
}
