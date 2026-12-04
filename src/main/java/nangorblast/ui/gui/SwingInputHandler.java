package nangorblast.ui.gui;

import nangorblast.core.Command;
import nangorblast.core.CommandSource;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class SwingInputHandler extends KeyAdapter implements CommandSource {
    // Jeda tahan sebelum auto-repeat aktif (mencegah tap biasa lompat 2 tile)
    private static final long HOLD_DELAY_MS = 220L;

    private final Queue<Command> oneShotQueue = new ConcurrentLinkedQueue<>();
    private volatile Command heldMove = null;
    private volatile long heldSinceMs = 0L;
    private boolean moveEmittedThisTick = false;

    @Override
    public void keyPressed(KeyEvent e) {
        Command moveCmd = toMoveCommand(e.getKeyCode());
        if (moveCmd != null) {
            // Abaikan event auto-repeat bawaan OS saat tombol yang sama masih ditahan
            if (heldMove != moveCmd) {
                heldMove = moveCmd;
                heldSinceMs = System.currentTimeMillis();
                oneShotQueue.offer(moveCmd); // langkah pertama langsung responsif
            }
            return;
        }

        switch (e.getKeyCode()) {
            case KeyEvent.VK_SPACE -> oneShotQueue.offer(Command.PLACE_BOMB);
            case KeyEvent.VK_E     -> oneShotQueue.offer(Command.DETONATE);
            case KeyEvent.VK_1     -> oneShotQueue.offer(Command.SELECT_NORMAL_BOMB);
            case KeyEvent.VK_2     -> oneShotQueue.offer(Command.SELECT_PUMPED_BOMB);
            case KeyEvent.VK_3     -> oneShotQueue.offer(Command.SELECT_REMOTE_BOMB);
            case KeyEvent.VK_P     -> oneShotQueue.offer(Command.PAUSE);
            case KeyEvent.VK_C     -> oneShotQueue.offer(Command.RESUME);
            case KeyEvent.VK_R     -> oneShotQueue.offer(Command.RESTART);
            case KeyEvent.VK_Q     -> oneShotQueue.offer(Command.QUIT_TO_MENU);
            default -> { }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        Command released = toMoveCommand(e.getKeyCode());
        if (released != null && released == heldMove) {
            heldMove = null;
        }
    }

    @Override
    public Command poll() {
        Command next = oneShotQueue.poll();
        if (next != null) {
            if (isMoveCommand(next)) {
                moveEmittedThisTick = true;
            }
            return next;
        }
        if (!moveEmittedThisTick
                && heldMove != null
                && System.currentTimeMillis() - heldSinceMs >= HOLD_DELAY_MS) {
            moveEmittedThisTick = true;
            return heldMove;
        }
        moveEmittedThisTick = false;
        return null;
    }

    private Command toMoveCommand(int keyCode) {
        return switch (keyCode) {
            case KeyEvent.VK_W, KeyEvent.VK_UP    -> Command.MOVE_UP;
            case KeyEvent.VK_S, KeyEvent.VK_DOWN  -> Command.MOVE_DOWN;
            case KeyEvent.VK_A, KeyEvent.VK_LEFT  -> Command.MOVE_LEFT;
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> Command.MOVE_RIGHT;
            default -> null;
        };
    }

    private boolean isMoveCommand(Command cmd) {
        return cmd == Command.MOVE_UP
                || cmd == Command.MOVE_DOWN
                || cmd == Command.MOVE_LEFT
                || cmd == Command.MOVE_RIGHT;
    }
}