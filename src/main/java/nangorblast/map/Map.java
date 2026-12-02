package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.core.Updatable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class Map implements Updatable {
    private final Tile[][] tiles;
    private final char[][] layoutSymbols;
    private final Block[][] blocks;
    private final int width;
    private final int height;
    private final Position playerSpawn;
    private final List<Position> enemySpawns;
    private final Position bossSpawn;
    private final Position exitPosition;
    private final List<Gate> gates;
    private GateState targetGateState = GateState.CLOSED;
    private Position lastPlayerPosition;
    private Set<Position> occupiedPositions;

    private Map(Tile[][] tiles, char[][] layoutSymbols, Block[][] blocks, Position playerSpawn,
                List<Position> enemySpawns, Position bossSpawn, Position exitPosition) {
        this.tiles = tiles;
        this.layoutSymbols = layoutSymbols;
        this.blocks = blocks;
        this.height = tiles.length;
        this.width = tiles[0].length;
        this.playerSpawn = playerSpawn;
        this.enemySpawns = List.copyOf(enemySpawns);
        this.bossSpawn = bossSpawn;
        this.exitPosition = exitPosition;
        this.lastPlayerPosition = playerSpawn;
        List<Gate> foundGates = new ArrayList<>();
        for (Tile[] row : tiles) {
            for (Tile tile : row) {
                if (tile instanceof Gate gate) {
                    foundGates.add(gate);
                }
            }
        }
        this.gates = List.copyOf(foundGates);
    }

    public static Map loadFromFile(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        MapValidator validator = new MapValidator();
        try {
            validator.validateLayout(lines);
        } catch (InvalidMapException e) {
            throw new IOException("Map tidak valid: " + path + ": " + e.getMessage(), e);
        }
        char[][] grid = new char[lines.size()][];
        Tile[][] tiles = new Tile[lines.size()][];
        Block[][] blocks = new Block[lines.size()][];
        Position spawn = null;
        List<Position> enemySpawns = new ArrayList<>();
        Position bossSpawn = null;
        Position exitPosition = null;
        for (int y = 0; y < lines.size(); y++) {
            grid[y] = lines.get(y).toCharArray();
            tiles[y] = new Tile[grid[y].length];
            blocks[y] = new Block[grid[y].length];
            for (int x = 0; x < grid[y].length; x++) {
                Position position = new Position(x, y);
                char symbol = grid[y][x];
                tiles[y][x] = createTile(position, symbol);
                blocks[y][x] = createBlock(position, symbol);
                if (blocks[y][x] != null) {
                    grid[y][x] = '.';
                }
                switch (symbol) {
                    case 'P' -> {
                        spawn = position;
                        grid[y][x] = '.';
                    }
                    case 'E' -> enemySpawns.add(position);
                    case 'B' -> bossSpawn = position;
                    case 'X' -> exitPosition = position;
                    default -> { }
                }
            }
        }
        Map map = new Map(tiles, grid, blocks, spawn, enemySpawns, bossSpawn, exitPosition);
        try {
            validator.validate(map);
        } catch (InvalidMapException e) {
            throw new IOException("Map tidak valid: " + path + ": " + e.getMessage(), e);
        }
        return map;
    }

    private static Block createBlock(Position position, char symbol) {
        return switch (symbol) {
            case '#' -> new IndestructibleBlock(position);
            case 'D' -> new DestructibleBlock(position);
            default -> null;
        };
    }

    private static Tile createTile(Position position, char symbol) {
        return switch (symbol) {
            case 'W' -> new WaterTile(position);
            case 'S' -> new Tile(position, TileType.SWITCH);
            case 'G', 'g' -> new Gate(position);
            case 'X' -> new Tile(position, TileType.EXIT);
            default -> new Tile(position, TileType.FLOOR);
        };
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Position getPlayerSpawn() { return playerSpawn; }
    public List<Position> getEnemySpawns() { return enemySpawns; }
    public Position getBossSpawn() { return bossSpawn; }
    // TODO(P1/P3): Gunakan posisi Exit untuk WIN setelah seluruh Normal Enemy dan Boss kalah.
    public Position getExitPosition() { return exitPosition; }
    public List<Gate> getGates() { return gates; }
    public GateState getTargetGateState() { return targetGateState; }

    public List<Block> getBlocks() {
        List<Block> result = new ArrayList<>();
        for (Block[] row : blocks) {
            for (Block block : row) {
                if (block != null) {
                    result.add(block);
                }
            }
        }
        return List.copyOf(result);
    }

    public Optional<Block> getBlockAt(Position position) {
        return isInside(position) ? Optional.ofNullable(blocks[position.y()][position.x()])
                : Optional.empty();
    }

    public boolean isInside(Position p) {
        return p.y() >= 0 && p.y() < height && p.x() >= 0 && p.x() < tiles[p.y()].length;
    }

    public Tile getTile(Position p) {
        if (!isInside(p)) {
            throw new IndexOutOfBoundsException("Posisi di luar map: " + p);
        }
        return tiles[p.y()][p.x()];
    }

    public char getSymbol(Position p) {
        if (!isInside(p)) {
            return ' ';
        }
        Block block = blocks[p.y()][p.x()];
        if (block != null && block.isActive()) {
            return block.getSymbol();
        }
        if (getTile(p) instanceof Gate gate) {
            return gate.getState() == GateState.OPEN ? 'g' : 'G';
        }
        return layoutSymbols[p.y()][p.x()];
    }

    public boolean isWalkable(Position p) {
        if (!isInside(p)) {
            return false;
        }
        Block block = blocks[p.y()][p.x()];
        return getTile(p).isWalkable() && (block == null || !block.blocksMovement());
    }

    public boolean blocksExplosion(Position p) {
        if (!isInside(p)) {
            return true;
        }
        Block block = blocks[p.y()][p.x()];
        return (block != null && block.blocksExplosion()) || getTile(p).blocksExplosion();
    }

    // TODO(P2): Panggil saat aktivasi Explosion; hentikan ray jika true, tanpa memasukkan tile Block ke area ledakan.
    public boolean applyExplosionHit(Position position, boolean canDestroyReinforced) {
        boolean stopPropagation = blocksExplosion(position);
        if (isInside(position)) {
            Block block = blocks[position.y()][position.x()];
            if (block != null && block.isActive()) {
                block.onExplosionHit(canDestroyReinforced);
            }
        }
        return stopPropagation;
    }

    // TODO(P3): Ambil posisi drop untuk membuat Power-Up tanpa mengundi peluang drop lagi.
    public List<Position> collectPowerUpDrops() {
        List<Position> drops = new ArrayList<>();
        for (Block block : getBlocks()) {
            if (block instanceof DestructibleBlock destructible
                    && destructible.consumePowerUpDrop()) {
                drops.add(block.getPosition());
            }
        }
        return List.copyOf(drops);
    }

    // TODO(P2): Terapkan multiplier ini pada kecepatan Player di tile saat ini.
    public double getPlayerMovementMultiplier(Position p) {
        return getTile(p).getPlayerMovementMultiplier();
    }

    // TODO(P2): Panggil setelah setiap perpindahan Player berhasil agar Switch terpicu saat masuk.
    public void onPlayerEnteredTile(Position position) {
        Tile tile = getTile(position);
        if (position.equals(lastPlayerPosition)) {
            return;
        }
        lastPlayerPosition = position;
        if (tile.getType() == TileType.SWITCH) {
            toggleAllGates();
        }
    }

    // TODO(P1/P2/P3): Kirim posisi Player, Enemy/Boss, dan bomb aktif sebelum event masuk tile dan update Map.
    public void setOccupiedPositions(Set<Position> positions) {
        occupiedPositions = Set.copyOf(positions);
    }

    private boolean isGateOccupied(Gate gate) {
        return occupiedPositions == null || occupiedPositions.contains(gate.getPosition());
    }

    private void toggleAllGates() {
        targetGateState = targetGateState == GateState.CLOSED
                ? GateState.OPEN : GateState.CLOSED;
        for (Gate gate : gates) {
            gate.requestState(targetGateState, isGateOccupied(gate));
        }
    }

    @Override
    public void update(double deltaTime) {
        for (Gate gate : gates) {
            gate.update(isGateOccupied(gate));
        }
    }
}
