package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.core.Updatable;

/**
 * STUB sementara milik P4.
 * P4 wajib mengganti isi kelas ini dengan pemuatan file config, validasi map (F00.3),
 * serta mekanisme lingkungan Blue Resort (Water Tile, Switch, Gate - F07.3.2).
 */
public class Map implements Updatable {
    private static final int WIDTH = 14;
    private static final int HEIGHT = 10;
    private final char[][] grid = new char[HEIGHT][WIDTH];

    public Map() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                boolean border = (y == 0 || y == HEIGHT - 1 || x == 0 || x == WIDTH - 1);
                grid[y][x] = border ? '#' : '.';
            }
        }
        grid[1][12] = 'X';
    }

    public int getWidth() { return WIDTH; }
    public int getHeight() { return HEIGHT; }
    public Position getPlayerSpawn() { return new Position(1, 1); }

    public boolean isInside(Position p) {
        return p.x() >= 0 && p.x() < WIDTH && p.y() >= 0 && p.y() < HEIGHT;
    }

    public char getSymbol(Position p) {
        return isInside(p) ? grid[p.y()][p.x()] : ' ';
    }

    public boolean isWalkable(Position position) {
        return isInside(position) && switch (getSymbol(position)) {
            case '#', 'D', 'R', 'G' -> false;
            default -> true;
        };
    }

    public double getPlayerMovementMultiplier(Position position) {
        return getSymbol(position) == 'W' ? 0.5 : 1.0;
    }

    public void removeBreakableBlock(Position position) {
        char symbol = getSymbol(position);
        if (symbol == 'D' || symbol == 'R') {
            grid[position.y()][position.x()] = '.';
        }
    }

    @Override
    public void update(double deltaTime) {
        // TODO(P4): perbarui mekanisme lingkungan map
    }
}