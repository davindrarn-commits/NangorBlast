package nangorblast.core;

/**
 * Kontrak untuk semua yang berperilaku seiring waktu (Player, Enemy, Bomb, ...).
 * ATURAN WAKTU: semua timer dihitung dari deltaTime. Dilarang memakai
 * Thread.sleep / System.currentTimeMillis / timer sendiri di modul lain.
 */
public interface Updatable {
    void update(double deltaTime);
}
