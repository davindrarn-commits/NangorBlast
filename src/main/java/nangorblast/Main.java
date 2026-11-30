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

import java.nio.file.Path;

public class Main {
    private static final String DEFAULT_MAP = "config/blue_resort.txt";

    public static void main(String[] args) throws Exception {
        Path mapPath = Path.of(args.length > 0 ? args[0] : DEFAULT_MAP);

        // Terminal dibuat SEKALI di sini, lalu dipakai bersama (menu, input, renderer).
        Terminal terminal = TerminalBuilder.builder().system(true).build();
        Attributes original = terminal.enterRawMode();
        ConsoleRenderer renderer = new ConsoleRenderer(terminal);
        MainMenu menu = new MainMenu(terminal);
        try {
            renderer.start();
            while (menu.show() == MenuAction.START) {
                playOnce(terminal, renderer, mapPath);
            }
        } finally {
            renderer.stop();
            terminal.setAttributes(original);
            terminal.close();
        }
    }

    private static void playOnce(Terminal terminal, ConsoleRenderer renderer, Path mapPath)
            throws InterruptedException {
        GameWorld world = new GameWorld(mapPath);
        world.initialize();

        InputHandler input = new InputHandler(terminal);
        GameLoop loop = new GameLoop(world, input, renderer);
        Thread inputThread = new Thread(input, "input");
        Thread loopThread = new Thread(loop, "game-loop");
        inputThread.start();
        loopThread.start();

        loopThread.join();      // loop selesai saat QUIT_TO_MENU
        input.stop();
        inputThread.join();     // pastikan thread input berhenti sebelum menu membaca terminal
    }
}
