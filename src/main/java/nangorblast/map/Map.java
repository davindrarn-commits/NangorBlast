package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.core.Updatable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * STUB sementara milik P4. P4: GANTI FILE INI dengan Map sesungguhnya
 * (Tile, Gate, Switch, validasi, dst). Pertahankan method yang dipakai P1:
 * getWidth, getHeight, getSymbol, isWalkable, getPlayerSpawn, update.
 */
public class Map implements Updatable {
    private final char[][] grid;
    private final int width;
    private final int height;
    private final Position playerSpawn;

    private Map(char[][] grid, Position playerSpawn) {
        this.grid = grid;
        this.height = grid.length;
        this.width = grid[0].length;
        this.playerSpawn = playerSpawn;
    }

    public static Map loadFromFile(Path path) throws IOException {
        List<String> lines = new ArrayList<>(Files.readAllLines(path));
        lines.removeIf(String::isBlank);
        if (lines.isEmpty()) {
            throw new IOException("File map kosong: " + path);
        }
        char[][] grid = new char[lines.size()][];
        Position spawn = null;
        for (int y = 0; y < lines.size(); y++) {
            grid[y] = lines.get(y).toCharArray();
            for (int x = 0; x < grid[y].length; x++) {
                if (grid[y][x] == 'P') {
                    spawn = new Position(x, y);
                    grid[y][x] = '.';
                }
            }
        }
        if (spawn == null) {
            throw new IOException("Map tidak punya titik spawn Player (P)");
        }
        return new Map(grid, spawn);
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Position getPlayerSpawn() { return playerSpawn; }

    public boolean isInside(Position p) {
        return p.y() >= 0 && p.y() < height && p.x() >= 0 && p.x() < grid[p.y()].length;
    }

    public char getSymbol(Position p) {
        return isInside(p) ? grid[p.y()][p.x()] : ' ';
    }

    /** Sementara: Block (# D R) dan Gate tertutup (G) menghalangi. */
    public boolean isWalkable(Position p) {
        if (!isInside(p)) {
            return false;
        }
        char c = getSymbol(p);
        return c != '#' && c != 'D' && c != 'R' && c != 'G';
    }

    @Override
    public void update(double deltaTime) {
        // TODO(P4): perbarui Gate yang menunggu tile kosong, dll.
    }
}
