package nangorblast.core;

/** Aturan skor (F08). */
public class Score {
    private static final int POINTS_PER_LIFE = 100;
    private static final int POINTS_PER_SECOND = 10;

    private int value = 0;

    // TODO(P3): ganti jadi addEnemyDefeated(Enemy) / addBossDefeated(Boss)
    //           yang membaca enemy.getScoreValue() bila kelas Enemy sudah ada.
    public void addPoints(int points) {
        value += points;
    }

    /** Bonus hanya diberikan saat WIN: 100 per nyawa tersisa + 10 per detik tersisa. */
    public void applyWinBonus(int lives, int remainingSeconds) {
        value += lives * POINTS_PER_LIFE + remainingSeconds * POINTS_PER_SECOND;
    }

    public void reset() { value = 0; }

    public int getValue() { return value; }
}
