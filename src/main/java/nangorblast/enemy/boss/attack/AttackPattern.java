package nangorblast.enemy.boss.attack;

import java.util.List;

import nangorblast.core.Position;
import nangorblast.map.Map;

/**
 * Pola serangan boss (Strategy). Tiap jenis serangan menentukan sendiri
 * tile sasaran, durasi per fase, dan apakah membuat boss rentan setelahnya.
 */
public abstract class AttackPattern {
    protected final AttackType type;
    protected final double duration;
    protected final double phaseTwoDuration;
    protected final boolean triggersVulnerability;

    protected AttackPattern(AttackType type, double duration, double phaseTwoDuration,
                            boolean triggersVulnerability) {
        this.type = type;
        this.duration = duration;
        this.phaseTwoDuration = phaseTwoDuration;
        this.triggersVulnerability = triggersVulnerability;
    }

    /** Apakah pola ini bisa dipakai sesuai kondisi dan jangkauannya (F05.3.1 poin 2). */
    public boolean canUse(AttackContext ctx) {
        return true;
    }

    /**
     * Tile yang akan terkena serangan. Dipanggil SEKALI saat Warning dimulai;
     * hasilnya ditampilkan sebagai peringatan '!' lalu dikunci sampai serangan selesai.
     */
    public abstract List<Position> computeTargetTiles(AttackContext ctx);

    /**
     * Tile yang sedang berbahaya pada detik ke-{@code elapsed} serangan.
     * Default: seluruh tile sasaran berbahaya selama serangan aktif.
     * Projectile (Bubble Attack) meng-override agar hanya posisi gelembung yang berbahaya.
     */
    public List<Position> getActiveTiles(List<Position> lockedTiles, double elapsed, double activeDuration) {
        return lockedTiles;
    }

    public double getDuration(int phase) {
        return phase >= 2 ? phaseTwoDuration : duration;
    }

    public boolean triggersVulnerability() {
        return triggersVulnerability;
    }

    public AttackType getType() {
        return type;
    }

    /** Serangan boss tidak merusak block dan berhenti saat mengenai Block / Gate tertutup / batas map. */
    protected static boolean isBlocking(Map map, Position tile) {
        return !map.isInside(tile) || map.blocksExplosion(tile);
    }
}
