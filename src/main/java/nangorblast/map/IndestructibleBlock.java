package nangorblast.map;

import nangorblast.core.Position;

public final class IndestructibleBlock extends Block {
    public IndestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public char getSymbol() { return '#'; }

    @Override
    public void onExplosionHit(boolean canDestroyReinforced) {
    }
}
