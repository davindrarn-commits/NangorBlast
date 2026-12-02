package nangorblast.core;

import nangorblast.bomb.BombType;
import nangorblast.ui.Renderer;

/**
 * Jantung game. Tiap siklus: ambil Command -> (bila PLAYING) update(deltaTime)
 * -> cek game over -> render.
 * PAUSED hanya berarti update tidak dipanggil (loop tetap hidup agar bisa
 * memproses RESUME / RESTART / QUIT_TO_MENU).
 */
public class GameLoop implements Runnable {
    private static final long FRAME_NANOS = 50_000_000L; // 20 siklus per detik
    private static final double MAX_DELTA = 0.25;        // batasi lonjakan waktu (mis. setelah macet)

    private final GameWorld world;
    private final InputHandler inputHandler;
    private final Renderer renderer;
    private volatile boolean running;
    private volatile Throwable failure;
    private double lastDeltaTime;

    public GameLoop(GameWorld world, InputHandler inputHandler, Renderer renderer) {
        this.world = world;
        this.inputHandler = inputHandler;
        this.renderer = renderer;
    }

    @Override
    public void run() {
        running = true;
        try {
            long last = System.nanoTime();
            while (running) {
                long frameStart = System.nanoTime();
                lastDeltaTime = Math.min((frameStart - last) / 1_000_000_000.0, MAX_DELTA);
                last = frameStart;

                processInput();
                if (world.getGameState() == GameState.PLAYING) {
                    tick(lastDeltaTime);
                }
                if (running) {
                    renderer.render(world);
                }

                long sleepMs = (FRAME_NANOS - (System.nanoTime() - frameStart)) / 1_000_000L;
                if (running && sleepMs > 0) {
                    Thread.sleep(sleepMs); // satu-satunya tempat sleep: pengatur laju loop
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException e) {
            // Jangan biarkan thread mati diam-diam: Main akan menampilkan pesannya.
            failure = e;
        } finally {
            running = false;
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

    /** Penyebab loop berhenti karena error, atau null bila berhenti normal. */
    public Throwable getFailure() {
        return failure;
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
                // Masang bom, milih jenis bom, atau detonate Remote Bomb saat PLAYING.
                if (state == GameState.PLAYING) {
                    var player = world.getPlayer();

                    switch (command) {
                        case PLACE_BOMB -> player.placeBomb(world);
                        case DETONATE -> player.detonateRemoteBombs(world);
                        case SELECT_NORMAL_BOMB -> player.selectBomb(BombType.NORMAL);
                        case SELECT_PUMPED_BOMB -> player.selectBomb(BombType.PUMPED);
                        case SELECT_REMOTE_BOMB -> player.selectBomb(BombType.REMOTE);
                    }
                }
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
            world.getPlayer().move(direction, lastDeltaTime, world);
        }
    }

    private void checkGameOver() {
        if (world.getGameState() != GameState.PLAYING) {
            return;
        }
        if (world.getRemainingSeconds() <= 0 || world.getPlayer().getLives() <= 0) {
            world.onLose();
        } else if (world.allBossesDefeated() && world.isPlayerOnExit()) {
            world.onWin();
        }
    }
}
