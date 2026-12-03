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
        String errorMessage = null;
        while (true) {
            StringBuilder screen = new StringBuilder();
            screen.append(CLEAR).append("NANGOR BLAST").append(NL).append(NL)
                  .append("1. Start Game").append(NL)
                  .append("2. How to Play").append(NL)
                  .append("3. Exit").append(NL).append(NL);
            if (errorMessage != null) {
                screen.append(errorMessage).append(NL);
            }
            screen.append("Pilih (1-3): ");

            out.print(screen);
            out.flush();

            int ch = terminal.reader().read();
            if (ch < 0) {
                return MenuAction.EXIT;
            }
            int choice = ch - '0';
            if (choice == 2) {
                showHowToPlay();
                errorMessage = null;
                continue;
            }
            MenuAction action = handleChoice(choice);
            if (action != null) {
                return action;
            }
            errorMessage = "Pilihan tidak valid! Masukkan angka 1, 2, atau 3.";
        }
    }

    /** Mengembalikan aksi untuk dijalankan Main, atau null bila pilihan tidak valid. */
    public MenuAction handleChoice(int choice) throws IOException {
        return switch (choice) {
            case 1 -> MenuAction.START;
            case 2 -> {
                showHowToPlay();
                yield null;
            }
            case 3 -> MenuAction.EXIT;
            default -> null;
        };
    }

    public void showHowToPlay() throws IOException {
        out.print(CLEAR + "HOW TO PLAY" + NL + NL
                + "Tujuan: Kalahkan seluruh musuh & Boss, lalu capai pintu keluar (X)." + NL + NL
                + "Kontrol:" + NL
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

    /** Menampilkan pesan (mis. map tidak valid / error) dan menunggu satu tombol. */
    public void showMessage(String title, String message) throws IOException {
        out.print(CLEAR + title + NL + NL
                + message.replace("\n", NL) + NL + NL
                + "Tekan tombol apa saja untuk kembali ke menu...");
        out.flush();
        terminal.reader().read();
    }
}