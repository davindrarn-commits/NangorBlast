package nangorblast.ui;

import org.jline.terminal.Terminal;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Menu utama (F09.1): Start Game, How to Play, Exit.
 * Berjalan SEBELUM thread input game dimulai, jadi aman membaca terminal langsung.
 */
public class MainMenu {
    private static final String CLEAR = "\033[2J\033[H\033[?25l";
    private static final String NL = "\r\n";

    private final Terminal terminal;
    private final PrintWriter out;

    public MainMenu(Terminal terminal) {
        this.terminal = terminal;
        this.out = terminal.writer();
    }

    /** Menampilkan menu sampai pemain memilih Start Game atau Exit. */
    public MenuAction show() throws IOException {
        while (true) {
            out.print(CLEAR + "NANGOR BLAST" + NL + NL
                    + "1. Start Game" + NL
                    + "2. How to Play" + NL
                    + "3. Exit" + NL + NL
                    + "Pilih (1-3): ");
            out.flush();
            int ch = terminal.reader().read();
            if (ch < 0) {
                return MenuAction.EXIT;
            }
            MenuAction action = handleChoice(ch - '0');
            if (action != null) {
                return action;
            }
        }
    }

    /** Mengembalikan aksi untuk dijalankan Main, atau null bila hanya menampilkan layar. */
    public MenuAction handleChoice(int choice) throws IOException {
        switch (choice) {
            case 1: return MenuAction.START;
            case 2: showHowToPlay(); return null;
            case 3: return MenuAction.EXIT;
            default: return null;
        }
    }

    public void showHowToPlay() throws IOException {
        out.print(CLEAR + "HOW TO PLAY" + NL + NL
                + "WASD / panah  : bergerak" + NL
                + "Spasi         : pasang bomb" + NL
                + "E             : detonasi Remote Bomb" + NL
                + "1 / 2 / 3     : pilih Normal / Pumped / Remote Bomb" + NL
                + "P             : jeda      C: lanjut" + NL
                + "R             : restart   Q: kembali ke menu (saat jeda / game over)" + NL + NL
                + "Tekan tombol apa saja untuk kembali...");
        out.flush();
        terminal.reader().read();
    }
}
