package nangorblast.map;

import nangorblast.core.Position;

import java.util.Objects;

public abstract class Block {
    private final Position position;
    private boolean active = true;

    protected Block(Position position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    public Position getPosition() { return position; }
    public boolean isActive() { return active; }
    public boolean blocksMovement() { return active; }
    public boolean blocksExplosion() { return active; }

    public abstract char getSymbol();

    public abstract void onExplosionHit(boolean canDestroyReinforced);

    protected final void destroy() { active = false; }
}
