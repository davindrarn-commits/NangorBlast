package nangorblast.bomb;

import nangorblast.core.Position;
import nangorblast.player.Player;

public final class PumpedBomb extends Bomb {
    private static final double FUSE_TIME = 4.5;
    private static final double TIME_EPSILON = 1e-9;
    private static final int RANGE_BONUS = 2;
    private static final int MAX_RANGE = 7;

    public PumpedBomb(Position position, Player owner) {
        super(position, BombType.PUMPED, owner, FUSE_TIME,
                Math.min(MAX_RANGE, owner.getBlastRange() + RANGE_BONUS));
    }

    @Override
    public void update(double deltaTime) {
        if (!Double.isFinite(deltaTime) || deltaTime < 0.0) {
            throw new IllegalArgumentException(
                    "deltaTime harus terbatas dan nonnegatif");
        }
        if (active) {
            remainingFuseTime = Math.max(0.0, remainingFuseTime - deltaTime);
        }
    }

    // bom siap meledak jika diminta meledak atau saat fuse time habis    
    @Override
    public boolean isReadyToDetonate() {
        return active && (detonationRequested || remainingFuseTime <= TIME_EPSILON);
    }

    @Override
    public int getBossDamage() {
        return 2;
    }

    @Override
    public boolean canDestroyReinforcedBlock() {
        return true;
    }
}