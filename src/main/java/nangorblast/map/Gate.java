package nangorblast.map;

import nangorblast.core.Position;

import java.util.Objects;

public class Gate extends Tile {
    private GateState state = GateState.CLOSED;
    private boolean pendingClose;

    public Gate(Position position) {
        super(position, TileType.GATE);
    }

    public GateState getState() { return state; }
    public boolean isPendingClose() { return pendingClose; }

    public void requestState(GateState target, boolean occupied) {
        Objects.requireNonNull(target, "target");
        if (target == GateState.OPEN) {
            state = GateState.OPEN;
            pendingClose = false;
        } else if (state == GateState.OPEN && occupied) {
            pendingClose = true;
        } else {
            state = GateState.CLOSED;
            pendingClose = false;
        }
    }

    public void update(boolean occupied) {
        if (pendingClose && !occupied) {
            state = GateState.CLOSED;
            pendingClose = false;
        }
    }

    @Override
    public boolean isWalkable() { return state == GateState.OPEN; }

    @Override
    public boolean blocksExplosion() { return state == GateState.CLOSED; }
}
