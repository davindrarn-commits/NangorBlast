package nangorblast.map;

import nangorblast.core.Position;

import java.util.Objects;

public class Tile {
    private final Position position;
    private final TileType type;

    public Tile(Position position, TileType type) {
        this.position = Objects.requireNonNull(position, "position");
        this.type = Objects.requireNonNull(type, "type");
    }

    public Position getPosition() { return position; }
    public TileType getType() { return type; }
    public boolean isWalkable() { return true; }
    public boolean blocksExplosion() { return false; }
    public double getPlayerMovementMultiplier() { return 1.0; }
}
