package nangorblast.core;

import nangorblast.ui.Renderer;

/**
 * Jantung game. Tiap siklus: ambil Command -> (bila PLAYING) update(deltaTime)
 * -> cek game over -> render.
 * PAUSED hanya berarti update tidak dipanggil (loop tetap hidup agar bisa
 * memproses RESUME / RESTART / QUIT_TO_MENU).
 */
public class GameLoop implements Runnable {
    private static final long FRAME_NANOS = 50_000_000L; // 20 siklus per detik

    private final GameWorld world;
    private final InputHandler inputHandler;
    private final Renderer renderer;
    private volatile boolean running;

    public GameLoop(GameWorld world, InputHandler inputHandler, Renderer renderer) {
        this.world = world;
        this.inputHandler = inputHandler;
        this.renderer = renderer;
    }

    @Override
    public void run() {
        running = true;
        long last = System.nanoTime();
        while (running) {
            long frameStart = System.nanoTime();
            double deltaTime = (frameStart - last) / 1_000_000_000.0;
            last = frameStart;

            processInput();
            if (world.getGameState() == GameState.PLAYING) {
                tick(deltaTime);
            }
            if (running) {
                renderer.render(world);
            }

            long sleepMs = (FRAME_NANOS - (System.nanoTime() - frameStart)) / 1_000_000L;
            if (running && sleepMs > 0) {
                try {
                    Thread.sleep(sleepMs); // satu-satunya tempat sleep: pengatur laju loop
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    running = false;
                }
            }
        }
    }

    public void tick(double deltaTime) {
        world.update(deltaTime);
        checkGameOver();
    }

    public void pause() {
        if (world.getGameState() == GameState.PLAYING) {
            world.setGameState(GameState.PAUSED);
        }
    }

    public void resume() {
        if (world.getGameState() == GameState.PAUSED) {
            world.setGameState(GameState.PLAYING);
        }
    }

    public void stop() {
        running = false;
    }

    private void processInput() {
        Command command;
        while ((command = inputHandler.poll()) != null) {
            handle(command);
        }
    }

    private void handle(Command command) {
        GameState state = world.getGameState();
        boolean ended = state == GameState.PAUSED || state == GameState.WIN || state == GameState.LOSE;

        switch (command) {
            case MOVE_UP -> move(Direction.UP);
            case MOVE_DOWN -> move(Direction.DOWN);
            case MOVE_LEFT -> move(Direction.LEFT);
            case MOVE_RIGHT -> move(Direction.RIGHT);
            case PLACE_BOMB, DETONATE, SELECT_NORMAL_BOMB, SELECT_PUMPED_BOMB, SELECT_REMOTE_BOMB -> {
                // TODO(P2): panggil world.getPlayer().placeBomb(world) / detonateRemoteBombs(world)
                //           / selectBomb(BombType) sesuai command (hanya saat PLAYING).
            }
            case PAUSE -> pause();
            case RESUME -> resume();
            case RESTART -> {
                if (ended) {
                    world.restart();
                }
            }
            case QUIT_TO_MENU -> {
                if (ended) {
                    world.setGameState(GameState.MENU);
                    running = false;
                }
            }
        }
    }

    private void move(Direction direction) {
        if (world.getGameState() == GameState.PLAYING) {
            world.getPlayer().move(direction, 0.0, world);
        }
    }

    private void checkGameOver() {
        if (world.getGameState() != GameState.PLAYING) {
            return;
        }
        if (world.getRemainingSeconds() <= 0 || world.getPlayer().getLives() <= 0) {
            world.onLose();
        }
        // TODO(P3/P4): WIN bila semua Boss kalah dan Player mencapai Exit -> world.onWin()
    }
}
