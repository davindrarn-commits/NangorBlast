package nangorblast.core;

/** Koordinat tile (kolom x, baris y), dimulai dari 0. Record: equals/hashCode otomatis. */
public record Position(int x, int y) {

    public int getX() { return x; }
    public int getY() { return y; }

    public Position translate(Direction direction) {
        return new Position(x + direction.dx(), y + direction.dy());
    }
}
