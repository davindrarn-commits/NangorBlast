package nangorblast.map;

import nangorblast.core.Position;

public class WaterTile extends Tile {
    private final double movementMultiplier = 0.5;

    public WaterTile(Position position) {
        super(position, TileType.WATER);
    }

    @Override
    public double getPlayerMovementMultiplier() {
        return movementMultiplier;
    }
}
