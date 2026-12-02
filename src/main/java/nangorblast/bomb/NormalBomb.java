package nangorblast.bomb;

import nangorblast.core.Position;
import nangorblast.player.Player;

public final class NormalBomb extends Bomb {
    private static final double FUSE_TIME = 3.0;
    private static final double TIME_EPSILON = 1e-9;

    public NormalBomb(Position position, Player owner) {
        super(position, BombType.NORMAL, owner, FUSE_TIME, owner.getBlastRange());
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

    @Override
    public boolean isReadyToDetonate() {
        // toleransi untuk pembulatan double saat fuse dikurangi per tick
        return active && (detonationRequested || remainingFuseTime <= TIME_EPSILON);
    }

    @Override
    public int getBossDamage() {
        return 1;
    }

    @Override
    public boolean canDestroyReinforcedBlock() {
        return false;
    }
}