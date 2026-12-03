package nangorblast.map;

import nangorblast.core.Direction;
import nangorblast.core.Position;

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

    private static class SearchState {
        final Position position;
        final boolean gatesOpen;
        final boolean visitedBoss;

        SearchState(Position position, boolean gatesOpen, boolean visitedBoss) {
            this.position = position;
            this.gatesOpen = gatesOpen;
            this.visitedBoss = visitedBoss;
        }
    }

    private void validateReachability(Map map) throws InvalidMapException {
        boolean[][][][] visited = new boolean[map.getHeight()][map.getWidth()][2][2];
        ArrayDeque<SearchState> queue = new ArrayDeque<>();
        Position start = map.getPlayerSpawn();
        Position boss = map.getBossSpawn();
        Position exit = map.getExitPosition();
        boolean initiallyOpen = map.getTargetGateState() == GateState.OPEN;
        boolean initiallyAtBoss = start.equals(boss);
        queue.addLast(new SearchState(start, initiallyOpen, initiallyAtBoss));
        visited[start.y()][start.x()][initiallyOpen ? 1 : 0][initiallyAtBoss ? 1 : 0] = true;

        while (!queue.isEmpty()) {
            SearchState current = queue.removeFirst();
            if (current.visitedBoss && current.position.equals(exit)) {
                return;
            }
            for (Direction direction : Direction.values()) {
                Position next = current.position.translate(direction);
                if (!map.isInside(next)) {
                    continue;
                }
                char symbol = map.getSymbol(next);
                if (symbol == '#' || ((symbol == 'G' || symbol == 'g') && !current.gatesOpen)) {
                    continue;
                }
                boolean gatesOpen = symbol == 'S' ? !current.gatesOpen : current.gatesOpen;
                boolean visitedBoss = current.visitedBoss || next.equals(boss);
                int gateIndex = gatesOpen ? 1 : 0;
                int bossIndex = visitedBoss ? 1 : 0;
                if (!visited[next.y()][next.x()][gateIndex][bossIndex]) {
                    visited[next.y()][next.x()][gateIndex][bossIndex] = true;
                    queue.addLast(new SearchState(next, gatesOpen, visitedBoss));
                }
            }
        }
        throw new InvalidMapException("Tidak ditemukan jalur Player menuju Boss lalu Exit "
                + "dengan aturan Block/Switch/Gate");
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
