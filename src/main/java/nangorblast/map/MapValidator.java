package nangorblast.map;

import nangorblast.core.Position;

import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MapValidator {
    private static final int REQUIRED_WIDTH = 14;
    private static final int REQUIRED_HEIGHT = 10;
    private static final int REQUIRED_ENEMIES = 5;
    private static final String ALLOWED_SYMBOLS = "#.DPEBXWSGg";

    public void validateLayout(List<String> layout) throws InvalidMapException {
        if (layout == null || layout.size() != REQUIRED_HEIGHT) {
            throw new InvalidMapException("Map harus memiliki 10 baris; ditemukan "
                    + (layout == null ? "null" : layout.size()));
        }

        int players = 0;
        int enemies = 0;
        int bosses = 0;
        int exits = 0;
        for (int y = 0; y < layout.size(); y++) {
            String row = layout.get(y);
            if (row == null || row.length() != REQUIRED_WIDTH) {
                throw new InvalidMapException("Baris " + (y + 1)
                        + " harus memiliki 14 kolom; ditemukan "
                        + (row == null ? "null" : row.length()));
            }
            for (int x = 0; x < row.length(); x++) {
                char symbol = row.charAt(x);
                if (ALLOWED_SYMBOLS.indexOf(symbol) < 0) {
                    throw new InvalidMapException("Simbol tidak diperbolehkan '" + symbol
                            + "' pada baris " + (y + 1) + ", kolom " + (x + 1));
                }
                switch (symbol) {
                    case 'P' -> players++;
                    case 'E' -> enemies++;
                    case 'B' -> bosses++;
                    case 'X' -> exits++;
                    default -> { }
                }
            }
        }
        requireCount("spawn Player (P)", players, 1);
        requireCount("spawn Normal Enemy (E)", enemies, REQUIRED_ENEMIES);
        requireCount("spawn Boss (B)", bosses, 1);
        requireCount("Exit (X)", exits, 1);
    }

    public void validate(Map map) throws InvalidMapException {
        if (map == null) {
            throw new InvalidMapException("Map tidak boleh null");
        }
        if (map.getWidth() != REQUIRED_WIDTH || map.getHeight() != REQUIRED_HEIGHT) {
            throw new InvalidMapException("Ukuran map harus 14 x 10 tile");
        }
        List<Position> enemies = map.getEnemySpawns();
        if (enemies == null) {
            throw new InvalidMapException("Daftar spawn Normal Enemy tidak boleh null");
        }
        requireCount("spawn Normal Enemy (E)", enemies.size(), REQUIRED_ENEMIES);
        Set<Position> occupied = new HashSet<>();
        validatePosition(map, map.getPlayerSpawn(), "Player", occupied);
        for (int i = 0; i < enemies.size(); i++) {
            validatePosition(map, enemies.get(i), "Normal Enemy " + (i + 1), occupied);
        }
        validatePosition(map, map.getBossSpawn(), "Boss", occupied);
        validatePosition(map, map.getExitPosition(), "Exit", occupied);
        validateReachability(map);
    }

    private void validateReachability(Map map) throws InvalidMapException {
        new ReachabilitySearch(map).validate();
    }

    private enum Obstacle { NONE, INDESTRUCTIBLE, DESTRUCTIBLE }

    private record SearchState(int player, BigInteger removed, BigInteger openGates,
                               boolean targetOpen, boolean visitedBoss) { }

    private record Blast(BigInteger area, BigInteger removed) { }

    private static final class ReachabilitySearch {
        private static final int MAX_STATES = 100_000;
        private static final int NORMAL_RANGE = 1;
        private static final int PUMPED_RANGE = 3;
        private static final int[][] DIRECTIONS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

        private final int width;
        private final int height;
        private final TileType[] terrain;
        private final Obstacle[] obstacles;
        private final int boss;
        private final int exit;
        private final BigInteger gateMask;
        private final SearchState initial;

        private ReachabilitySearch(Map map) {
            width = map.getWidth();
            height = map.getHeight();
            terrain = new TileType[width * height];
            obstacles = new Obstacle[width * height];
            BigInteger gates = BigInteger.ZERO;
            BigInteger openGates = BigInteger.ZERO;
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    Position position = new Position(x, y);
                    int index = index(position);
                    Tile tile = map.getTile(position);
                    terrain[index] = tile.getType();
                    if (tile instanceof Gate gate) {
                        gates = gates.setBit(index);
                        if (gate.getState() == GateState.OPEN) {
                            openGates = openGates.setBit(index);
                        }
                    }
                    Block block = map.getBlockAt(position).orElse(null);
                    obstacles[index] = block == null || !block.isActive() ? Obstacle.NONE
                            : block instanceof DestructibleBlock ? Obstacle.DESTRUCTIBLE
                            : Obstacle.INDESTRUCTIBLE;
                }
            }
            gateMask = gates;
            boss = index(map.getBossSpawn());
            exit = index(map.getExitPosition());
            int spawn = index(map.getPlayerSpawn());
            initial = new SearchState(spawn, BigInteger.ZERO, openGates,
                    map.getTargetGateState() == GateState.OPEN, spawn == boss);
        }

        private int index(Position position) { return position.y() * width + position.x(); }

        private int neighbor(int tile, int[] direction) {
            int x = tile % width + direction[0];
            int y = tile / width + direction[1];
            return x < 0 || x >= width || y < 0 || y >= height ? -1 : y * width + x;
        }

        private boolean hasBlock(int tile, SearchState state) {
            return obstacles[tile] != Obstacle.NONE && !state.removed().testBit(tile);
        }

        private boolean isPassable(int tile, SearchState state) {
            return tile >= 0 && !hasBlock(tile, state)
                    && (!gateMask.testBit(tile) || state.openGates().testBit(tile));
        }

        private void validate() throws InvalidMapException {
            ArrayDeque<SearchState> queue = new ArrayDeque<>();
            Set<SearchState> seen = new HashSet<>();
            enqueue(initial, queue, seen);
            boolean bossReachable = false;
            while (!queue.isEmpty()) {
                SearchState state = queue.removeFirst();
                bossReachable |= state.visitedBoss();
                if (state.visitedBoss() && state.player() == exit) {
                    return;
                }
                for (int[] direction : DIRECTIONS) {
                    SearchState next = move(state, neighbor(state.player(), direction), -1);
                    if (next != null) {
                        enqueue(next, queue, seen);
                    }
                }
                addBombTransitions(state, NORMAL_RANGE, queue, seen);
                addBombTransitions(state, PUMPED_RANGE, queue, seen);
            }
            throw new InvalidMapException(bossReachable
                    ? "Tidak ditemukan jalur menuju Exit setelah mencapai Boss, dengan aturan Block/Switch/Gate"
                    : "Tidak ditemukan jalur Player menuju Boss, dengan aturan Block/Switch/Gate");
        }

        private void enqueue(SearchState state, ArrayDeque<SearchState> queue,
                             Set<SearchState> seen) throws InvalidMapException {
            if (seen.add(state)) {
                if (seen.size() > MAX_STATES) {
                    throw new InvalidMapException("Validasi jalur belum dapat disimpulkan: "
                            + "jumlah keadaan melebihi batas " + MAX_STATES);
                }
                queue.addLast(state);
            }
        }

        private SearchState move(SearchState state, int next, int bomb) {
            if (next == bomb || !isPassable(next, state)) {
                return null;
            }
            boolean targetOpen = state.targetOpen();
            BigInteger openGates = state.openGates();
            if (terrain[next] == TileType.SWITCH) {
                targetOpen = !targetOpen;
                openGates = targetOpen ? gateMask
                        : bomb >= 0 && openGates.testBit(bomb)
                        ? BigInteger.ZERO.setBit(bomb) : BigInteger.ZERO;
            } else if (!targetOpen && gateMask.testBit(state.player())
                    && state.player() != bomb) {
                openGates = openGates.clearBit(state.player());
            }
            return new SearchState(next, state.removed(), openGates, targetOpen,
                    state.visitedBoss() || next == boss);
        }

        private void addBombTransitions(SearchState placed, int range,
                                        ArrayDeque<SearchState> queue, Set<SearchState> seen)
                throws InvalidMapException {
            int bomb = placed.player();
            SearchState optimistic = new SearchState(bomb, placed.removed(), gateMask,
                    true, placed.visitedBoss());
            if (blast(bomb, optimistic, range).removed().equals(placed.removed())) {
                return;
            }
            ArrayDeque<SearchState> escapeQueue = new ArrayDeque<>();
            Set<SearchState> escapeSeen = new HashSet<>();
            escapeQueue.add(placed);
            escapeSeen.add(placed);
            while (!escapeQueue.isEmpty()) {
                SearchState shelter = escapeQueue.removeFirst();
                Blast result = blast(bomb, shelter, range);
                if (!result.area().testBit(shelter.player())
                        && !result.removed().equals(placed.removed())) {
                    BigInteger openGates = shelter.targetOpen() ? shelter.openGates()
                            : shelter.openGates().clearBit(bomb);
                    enqueue(new SearchState(shelter.player(), result.removed(), openGates,
                            shelter.targetOpen(), shelter.visitedBoss()), queue, seen);
                }
                for (int[] direction : DIRECTIONS) {
                    SearchState next = move(shelter, neighbor(shelter.player(), direction), bomb);
                    if (next != null && escapeSeen.add(next)) {
                        escapeQueue.addLast(next);
                    }
                }
            }
        }

        private Blast blast(int bomb, SearchState state, int range) {
            BigInteger area = BigInteger.ZERO.setBit(bomb);
            BigInteger removed = state.removed();
            for (int[] direction : DIRECTIONS) {
                int tile = bomb;
                for (int step = 0; step < range; step++) {
                    tile = neighbor(tile, direction);
                    if (tile < 0) {
                        break;
                    }
                    if (hasBlock(tile, state)) {
                        if (obstacles[tile] == Obstacle.DESTRUCTIBLE) {
                            removed = removed.setBit(tile);
                        }
                        break;
                    }
                    if (gateMask.testBit(tile) && !state.openGates().testBit(tile)) {
                        break;
                    }
                    area = area.setBit(tile);
                }
            }
            return new Blast(area, removed);
        }
    }

    private void requireCount(String name, int actual, int expected)
            throws InvalidMapException {
        if (actual != expected) {
            throw new InvalidMapException("Map harus memiliki tepat " + expected
                    + " " + name + "; ditemukan " + actual);
        }
    }

    private void validatePosition(Map map, Position position, String name,
                                  Set<Position> occupied) throws InvalidMapException {
        if (position == null) {
            throw new InvalidMapException("Posisi " + name + " tidak ditemukan");
        }
        if (!map.isInside(position)) {
            throw new InvalidMapException("Posisi " + name + " di luar map: " + position);
        }
        if (!occupied.add(position)) {
            throw new InvalidMapException("Posisi " + name
                    + " bertumpuk dengan spawn atau Exit lain: " + position);
        }
        if (!map.isWalkable(position)) {
            throw new InvalidMapException("Posisi " + name
                    + " berada pada tile terhalang: " + position);
        }
    }
}
