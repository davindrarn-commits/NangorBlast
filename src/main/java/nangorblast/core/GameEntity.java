package nangorblast.core;

/**
 * Kontrak minimal untuk objek di dunia permainan (Enemy, Bomb, Explosion,
 * Block, PowerUp). Semua kelas itu sudah punya getPosition() dan isActive()
 * di class diagram, jadi cukup menambahkan "implements GameEntity".
 *
 * Yang juga berperilaku seiring waktu implement Updatable (Block tidak perlu).
 */
public interface GameEntity {
    Position getPosition();

    /** false = sudah tidak aktif dan akan dihapus dari dunia oleh GameWorld. */
    boolean isActive();
    
    default boolean blocksPlayerMovement() {
        return true;
    }
}
