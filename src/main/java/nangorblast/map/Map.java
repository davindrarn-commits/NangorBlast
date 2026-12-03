package nangorblast.map;

import nangorblast.core.Position;
import nangorblast.core.Updatable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class Map implements Updatable {
    private final char[][] grid;
    private final java.util.Map<Position, Block> blocks;
    private final int width;
    private final int height;
    private final Position playerSpawn;
    private final List<Position> enemySpawns;
    private final Position bossSpawn;
    private final Position exitPosition;
    private final List<Position> gatePositions;
    private final Set<Position> pendingGateClosures = new HashSet<>();
    private final ArrayDeque<Position> powerUpDrops = new ArrayDeque<>();
    private GateState targetGateState = GateState.CLOSED;
    private Position lastPlayerPosition;
    private Set<Position> occupiedPositions;

    private Map(char[][] grid, java.util.Map<Position, Block> blocks, Position playerSpawn,
                List<Position> enemySpawns, Position bossSpawn, Position exitPosition) {
        this.grid = grid;
        this.blocks = new LinkedHashMap<>(blocks);
        this.height = grid.length;
        this.width = grid[0].length;
        this.playerSpawn = playerSpawn;
        this.enemySpawns = List.copyOf(enemySpawns);
        this.bossSpawn = bossSpawn;
        this.exitPosition = exitPosition;
        this.lastPlayerPosition = playerSpawn;
        List<Position> foundGates = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (grid[y][x] == 'G' || grid[y][x] == 'g') {
                    grid[y][x] = 'G';
                    foundGates.add(new Position(x, y));
                }
            }
        }
        this.gatePositions = List.copyOf(foundGates);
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
        java.util.Map<Position, Block> blocks = new LinkedHashMap<>();
        Position spawn = null;
        List<Position> enemySpawns = new ArrayList<>();
        Position bossSpawn = null;
        Position exitPosition = null;
        for (int y = 0; y < lines.size(); y++) {
            grid[y] = lines.get(y).toCharArray();
            for (int x = 0; x < grid[y].length; x++) {
                Position position = new Position(x, y);
                switch (grid[y][x]) {
                    case '#' -> {
                        blocks.put(position, new IndestructibleBlock(position));
                        grid[y][x] = '.';
                    }
                    case 'D' -> {
                        blocks.put(position, new DestructibleBlock(position));
                        grid[y][x] = '.';
                    }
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
        Map map = new Map(grid, blocks, spawn, enemySpawns, bossSpawn, exitPosition);
        try {
            validator.validate(map);
        } catch (InvalidMapException e) {
            throw new IOException("Map tidak valid: " + path + ": " + e.getMessage(), e);
        }
        return map;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Position getPlayerSpawn() { return playerSpawn; }
    public List<Position> getEnemySpawns() { return enemySpawns; }
    public Position getBossSpawn() { return bossSpawn; }
    public Position getExitPosition() { return exitPosition; }
    public List<Position> getGatePositions() { return gatePositions; }
    public GateState getTargetGateState() { return targetGateState; }
    public List<Block> getBlocks() { return List.copyOf(blocks.values()); }

    public Optional<Block> getBlockAt(Position position) {
        return Optional.ofNullable(blocks.get(position));
    }

    public boolean isInside(Position p) {
        return p.x() >= 0 && p.x() < width && p.y() >= 0 && p.y() < height;
    }

    public char getSymbol(Position p) {
        if (!isInside(p)) {
            return ' ';
        }
        Block block = blocks.get(p);
        return block != null && block.isActive() ? block.getSymbol() : grid[p.y()][p.x()];
    }

    public boolean isWalkable(Position p) {
        return isInside(p) && switch (getSymbol(p)) {
            case '#', 'D', 'G' -> false;
            default -> true;
        };
    }

    public boolean blocksExplosion(Position p) {
        return !isInside(p) || switch (getSymbol(p)) {
            case '#', 'D', 'G' -> true;
            default -> false;
        };
    }

    public boolean applyExplosionHit(Position position, boolean canDestroyReinforced) {
        boolean stopPropagation = blocksExplosion(position);
        Block block = blocks.get(position);
        if (block != null && block.isActive()) {
            block.onExplosionHit(canDestroyReinforced);
            queuePowerUpDrop(block);
        }
        return stopPropagation;
    }

    public void removeBreakableBlock(Position position) {
        applyExplosionHit(position, false);
    }

    private void queuePowerUpDrop(Block block) {
        if (block instanceof DestructibleBlock destructible && destructible.consumePowerUpDrop()) {
            powerUpDrops.addLast(block.getPosition());
        }
    }

    // TODO(P3): Buat Power-Up dari posisi drop tanpa mengundi peluang drop lagi.
    public List<Position> collectPowerUpDrops() {
        blocks.values().forEach(this::queuePowerUpDrop);
        List<Position> drops = List.copyOf(powerUpDrops);
        powerUpDrops.clear();
        return drops;
    }

    public double getPlayerMovementMultiplier(Position p) {
        if (!isInside(p)) {
            throw new IndexOutOfBoundsException("Posisi di luar map: " + p);
        }
        return grid[p.y()][p.x()] == 'W' ? 0.5 : 1.0;
    }

    public void onPlayerEnteredTile(Position position) {
        if (!isInside(position)) {
            throw new IndexOutOfBoundsException("Posisi di luar map: " + position);
        }
        if (position.equals(lastPlayerPosition)) {
            return;
        }
        lastPlayerPosition = position;
        if (grid[position.y()][position.x()] == 'S') {
            toggleAllGates();
        }
    }

    public void onPlayerRespawned(Position position) {
        lastPlayerPosition = null;
        onPlayerEnteredTile(position);
    }

    public void setOccupiedPositions(Set<Position> positions) {
        occupiedPositions = Set.copyOf(positions);
    }

    private boolean isGateOccupied(Position position) {
        return occupiedPositions == null || occupiedPositions.contains(position);
    }

    private void toggleAllGates() {
        targetGateState = targetGateState == GateState.CLOSED ? GateState.OPEN : GateState.CLOSED;
        for (Position gate : gatePositions) {
            if (targetGateState == GateState.OPEN) {
                grid[gate.y()][gate.x()] = 'g';
                pendingGateClosures.remove(gate);
            } else if (grid[gate.y()][gate.x()] == 'g' && isGateOccupied(gate)) {
                pendingGateClosures.add(gate);
            } else {
                grid[gate.y()][gate.x()] = 'G';
                pendingGateClosures.remove(gate);
            }
        }
    }

    @Override
    public void update(double deltaTime) {
        pendingGateClosures.removeIf(gate -> {
            if (isGateOccupied(gate)) {
                return false;
            }
            grid[gate.y()][gate.x()] = 'G';
            return true;
        });
    }
}
