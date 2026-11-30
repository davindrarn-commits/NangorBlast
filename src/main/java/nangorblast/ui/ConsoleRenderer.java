package nangorblast.ui;

import nangorblast.core.GameState;
import nangorblast.core.GameWorld;
import nangorblast.core.Position;
import nangorblast.map.Map;
import org.jline.terminal.Terminal;

import java.io.PrintWriter;

/** Renderer CLI. Satu frame disusun dulu di buffer lalu ditulis sekali (anti-flicker). */
public class ConsoleRenderer implements Renderer {
    private static final String HOME = "\033[H";
    private static final String CLEAR_SCREEN = "\033[2J";
    private static final String CLEAR_LINE = "\033[K";
    private static final String CLEAR_BELOW = "\033[J";
    private static final String HIDE_CURSOR = "\033[?25l";
    private static final String SHOW_CURSOR = "\033[?25h";
    private static final String NL = "\r\n";

    private final PrintWriter out;

    public ConsoleRenderer(Terminal terminal) {
        this.out = terminal.writer();
    }

    public void start() {
        out.print(CLEAR_SCREEN + HOME + HIDE_CURSOR);
        out.flush();
    }

    public void stop() {
        out.print(SHOW_CURSOR + CLEAR_SCREEN + HOME);
        out.flush();
    }

    @Override
    public void render(GameWorld world) {
        StringBuilder sb = new StringBuilder(HOME);
        int seconds = world.getRemainingSeconds();
        line(sb, String.format("NANGOR BLAST  |  Skor: %d  |  Nyawa: %d  |  Waktu: %02d:%02d",
                world.getScore().getValue(), world.getPlayer().getLives(), seconds / 60, seconds % 60));
        line(sb, "");

        Map map = world.getCurrentMap();
        Position playerPos = world.getPlayer().getPosition();
        for (int y = 0; y < map.getHeight(); y++) {
            StringBuilder row = new StringBuilder();
            for (int x = 0; x < map.getWidth(); x++) {
                Position p = new Position(x, y);
                char symbol = p.equals(playerPos) ? 'P' : map.getSymbol(p);
                row.append(symbol).append(' ');
            }
            line(sb, row.toString());
        }
        line(sb, "");

        GameState state = world.getGameState();
        if (state == GameState.PAUSED) {
            line(sb, "== JEDA ==   [C] Lanjut   [R] Restart   [Q] Menu");
        } else if (state == GameState.WIN) {
            line(sb, "== MENANG ==   Skor akhir: " + world.getScore().getValue() + "   [R] Restart   [Q] Menu");
        } else if (state == GameState.LOSE) {
            line(sb, "== KALAH ==   [R] Restart   [Q] Menu");
        } else {
            line(sb, "[WASD/panah] Gerak  [Spasi] Bom  [E] Detonasi  [1/2/3] Pilih bom  [P] Jeda");
        }
        sb.append(CLEAR_BELOW);
        out.print(sb);
        out.flush();
    }

    private void line(StringBuilder sb, String text) {
        sb.append(text).append(CLEAR_LINE).append(NL);
    }
}
