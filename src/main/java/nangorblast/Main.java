package nangorblast;

import nangorblast.core.GameLoop;
import nangorblast.core.GameWorld;
import nangorblast.core.InputHandler;
import nangorblast.ui.ConsoleRenderer;
import nangorblast.ui.MainMenu;
import nangorblast.ui.MenuAction;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

public class Main {
    private static final String DEFAULT_MAP = "config/blue_resort.txt";

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equalsIgnoreCase("--gui")) {
            String[] guiArgs = args.length > 1
                    ? Arrays.copyOfRange(args, 1, args.length)
                    : new String[]{DEFAULT_MAP};
            nangorblast.ui.gui.GuiMain.main(guiArgs);
            return;
        }

        Path mapPath = Path.of(args.length > 0 ? args[0] : DEFAULT_MAP);

        // Terminal dibuat SEKALI di sini, lalu dipakai bersama (menu, input, renderer).
        Terminal terminal = TerminalBuilder.builder().system(true).build();
        Attributes original = terminal.enterRawMode();
        ConsoleRenderer renderer = new ConsoleRenderer(terminal);
        MainMenu menu = new MainMenu(terminal);

        // Terminal harus selalu dikembalikan, juga saat Ctrl+C atau error tak terduga.
        AtomicBoolean restored = new AtomicBoolean(false);
        Runnable restore = () -> {
            if (restored.compareAndSet(false, true)) {
                renderer.stop();
                terminal.setAttributes(original);
                try {
                    terminal.close();
                } catch (IOException ignored) {
                    // tidak ada yang bisa dilakukan lagi
                }
            }
        };
        Runtime.getRuntime().addShutdownHook(new Thread(restore, "restore-terminal"));

        try {
            renderer.start();
            while (menu.show() == MenuAction.START) {
                playOnce(terminal, renderer, menu, mapPath);
            }
        } finally {
            restore.run();
        }
    }

    private static void playOnce(Terminal terminal, ConsoleRenderer renderer, MainMenu menu, Path mapPath)
            throws InterruptedException, IOException {
        GameWorld world = new GameWorld(mapPath);
        try {
            world.initialize();
        } catch (IllegalStateException e) {
            menu.showMessage("Map tidak dapat dimuat", e.getMessage());
            return;
        }

        InputHandler input = new InputHandler(terminal);
        GameLoop loop = new GameLoop(world, input, renderer);
        Thread inputThread = new Thread(input, "input");
        Thread loopThread = new Thread(loop, "game-loop");
        inputThread.setDaemon(true);
        inputThread.start();
        loopThread.start();

        loopThread.join();      // loop selesai saat QUIT_TO_MENU atau error
        input.stop();
        inputThread.join();     // pastikan thread input berhenti sebelum menu membaca terminal

        if (loop.getFailure() != null) {
            menu.showMessage("Terjadi kesalahan saat bermain", String.valueOf(loop.getFailure()));
        }
    }
}