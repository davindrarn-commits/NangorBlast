package nangorblast.core;

import org.jline.terminal.Terminal;
import org.jline.utils.NonBlockingReader;

import java.io.IOException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Thread input. Hanya membaca tombol lalu memasukkan Command ke antrean;
 * TIDAK PERNAH mengubah state game (menghindari race condition).
 */
public class InputHandler implements Runnable, CommandSource {
    private static final int EOF = -1;
    private static final int READ_EXPIRED = -2;

    private final Terminal terminal;
    private final BlockingQueue<Command> queue = new LinkedBlockingQueue<>();
    private volatile boolean active = true;

    public InputHandler(Terminal terminal) {
        this.terminal = terminal;
    }

    @Override
    public void run() {
        NonBlockingReader reader = terminal.reader();
        try {
            while (active) {
                int ch = reader.read(100); // timeout agar bisa berhenti dengan cepat
                if (ch == READ_EXPIRED) {
                    continue;
                }
                if (ch == EOF) {
                    break;
                }
                Command command = toCommand(ch, reader);
                if (command != null) {
                    queue.offer(command);
                }
            }
        } catch (IOException e) {
            // Terminal ditutup: thread berhenti.
        }
    }

    /** Dipanggil GameLoop tiap siklus. Mengembalikan null bila antrean kosong. */
    @Override
    public Command poll() {
        return queue.poll();
    }

    public void stop() {
        active = false;
    }

    private Command toCommand(int ch, NonBlockingReader reader) throws IOException {
        if (ch == 27) { // escape sequence: tombol panah = ESC [ A/B/C/D (atau ESC O A/B/C/D)
            int second = reader.read(50);
            if (second == '[' || second == 'O') {
                int code = reader.read(50);
                switch (code) {
                    case 'A': return Command.MOVE_UP;
                    case 'B': return Command.MOVE_DOWN;
                    case 'C': return Command.MOVE_RIGHT;
                    case 'D': return Command.MOVE_LEFT;
                    default: return null;
                }
            }
            return null;
        }
        switch (Character.toLowerCase((char) ch)) {
            case 'w': return Command.MOVE_UP;
            case 's': return Command.MOVE_DOWN;
            case 'a': return Command.MOVE_LEFT;
            case 'd': return Command.MOVE_RIGHT;
            case ' ': return Command.PLACE_BOMB;
            case 'e': return Command.DETONATE;
            case '1': return Command.SELECT_NORMAL_BOMB;
            case '2': return Command.SELECT_PUMPED_BOMB;
            case '3': return Command.SELECT_REMOTE_BOMB;
            case 'p': return Command.PAUSE;
            case 'c': return Command.RESUME;
            case 'r': return Command.RESTART;
            case 'q': return Command.QUIT_TO_MENU;
            default: return null;
        }
    }
}