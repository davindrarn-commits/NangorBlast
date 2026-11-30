package nangorblast.player;

import nangorblast.core.Direction;
import nangorblast.core.GameWorld;
import nangorblast.core.Position;
import nangorblast.core.Updatable;

/**
 * STUB sementara milik P2. P2: GANTI FILE INI dengan Player sesungguhnya
 * (bomb, power-up, speed, respawn, dst). Pertahankan method yang dipakai P1:
 * move(direction, deltaTime, world), update, getPosition, getLives.
 */
public class Player implements Updatable {
    private Position position;
    private Direction direction = Direction.DOWN;
    private int lives = 3;

    public Player(Position spawn) {
        this.position = spawn;
    }

    public void move(Direction direction, double deltaTime, GameWorld world) {
        this.direction = direction;
        Position next = position.translate(direction);
        if (world.getCurrentMap().isWalkable(next)) {
            position = next;
        }
    }

    @Override
    public void update(double deltaTime) {
        // TODO(P2): invulnerability timer, dll.
    }

    public Position getPosition() { return position; }
    public Direction getDirection() { return direction; }
    public int getLives() { return lives; }
}
