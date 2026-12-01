package nangorblast.core;

/** Perintah dari pemain. InputHandler menghasilkan, GameLoop mengonsumsi. */
public enum Command {
    MOVE_UP, MOVE_DOWN, MOVE_LEFT, MOVE_RIGHT,
    PLACE_BOMB, DETONATE,
    SELECT_NORMAL_BOMB, SELECT_PUMPED_BOMB, SELECT_REMOTE_BOMB,
    PAUSE, RESUME, RESTART, QUIT_TO_MENU
}
