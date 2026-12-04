package nangorblast.ui.gui;

import nangorblast.core.Direction;
import nangorblast.core.Position;

import java.awt.image.BufferedImage;

public class PlayerAnimator {
    private static final long STEP_DURATION_MS = 180L;

    private Position lastPos;
    private Direction facing = Direction.DOWN;
    private boolean useLeftFoot = true;
    private long stepUntilMs = 0L;

    public BufferedImage resolve(Position currentPos, Direction modelDir, AssetManager assets) {
        long now = System.currentTimeMillis();

        if (modelDir != null) {
            facing = modelDir;
        } else if (lastPos != null && !lastPos.equals(currentPos)) {
            facing = inferDirection(lastPos, currentPos);
        }

        if (lastPos != null && !lastPos.equals(currentPos)) {
            useLeftFoot = !useLeftFoot;
            stepUntilMs = now + STEP_DURATION_MS;
        }
        lastPos = currentPos;

        int frame = (now < stepUntilMs) ? (useLeftFoot ? 1 : 2) : 0;
        return assets.getPlayerSprite(facing, frame);
    }

    public void reset() {
        lastPos = null;
        facing = Direction.DOWN;
        stepUntilMs = 0L;
    }

    private Direction inferDirection(Position from, Position to) {
        int dx = to.x() - from.x(); // ganti ke getX()/getY() jika Position bukan record
        int dy = to.y() - from.y();
        if (dx < 0) return Direction.LEFT;
        if (dx > 0) return Direction.RIGHT;
        if (dy < 0) return Direction.UP;
        return Direction.DOWN;
    }
}