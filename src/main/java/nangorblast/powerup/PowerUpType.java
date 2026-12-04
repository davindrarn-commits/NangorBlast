package nangorblast.powerup;

/** Jenis Power-Up (F06.2) beserta simbol legendanya (F07.2). */
public enum PowerUpType {
    BOMB_UP('+'),
    FIRE_UP('f'),
    SPEED_UP('s'),
    REMOTE_DETONATOR('r'),
    HEART('h');

    private final char symbol;

    PowerUpType(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }
}
