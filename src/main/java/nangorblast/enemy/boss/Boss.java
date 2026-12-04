package nangorblast.enemy.boss;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

import nangorblast.core.Direction;
import nangorblast.core.GameWorld;
import nangorblast.core.Position;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.boss.attack.AttackContext;
import nangorblast.enemy.boss.attack.AttackPattern;
import nangorblast.player.DamageActivation;
import nangorblast.player.Player;

/**
 * Boss Enemy (F05.3.1). Siklus serangan:
 * IDLE -> WARNING (1 dtk, tile '!') -> ATTACKING (durasi pola) -> COOLDOWN (5 dtk) -> WARNING ...
 *
 * - Pola dipilih acak dari pola yang bisa dipakai, tidak sama dua kali berturut-turut.
 * - Arah & target dikunci saat Warning dimulai.
 * - Player di area serangan saat aktif kehilangan 1 nyawa, maksimal sekali per aktivasi.
 * - Rentan hanya 4 detik pertama cooldown setelah pola tertentu.
 * - Fase 2 saat health <= setengah health maksimum.
 *
 * Subclass cukup menentukan daftar pola serangan (Template Method: createAttackPatterns).
 */
public abstract class Boss extends Enemy {
    public static final double WARNING_DURATION = 1.0;
    public static final double COOLDOWN_DURATION = 5.0;
    public static final double VULNERABLE_DURATION = 4.0;
    /** Jeda sebelum serangan pertama agar Player sempat bergerak. */
    public static final double INITIAL_DELAY = 2.0;

    protected final int maxHealth;
    protected final List<AttackPattern> attackPatterns;
    protected final RandomGenerator random;

    protected int currentPhase = 1;
    protected BossState state = BossState.IDLE;
    protected double stateTimer = INITIAL_DELAY;
    protected AttackPattern attackPattern;
    protected AttackPattern lastAttackPattern;
    protected double attackElapsed;
    protected boolean vulnerable;
    protected double vulnerableTimer;
    protected Position lockedTarget;

    private List<Position> lockedTiles = List.of();
    private List<Position> warningTiles = List.of();
    private List<Position> activeTiles = List.of();
    private DamageActivation attackActivation;

    protected Boss(GameWorld world, Position position, int maxHealth, int scoreValue,
                   RandomGenerator random) {
        super(world, position, maxHealth, 0.0, scoreValue);
        this.maxHealth = maxHealth;
        this.random = Objects.requireNonNull(random, "random");
        List<AttackPattern> patterns = createAttackPatterns();
        if (patterns == null || patterns.isEmpty()) {
            throw new IllegalStateException("Boss harus memiliki minimal satu pola serangan");
        }
        this.attackPatterns = List.copyOf(patterns);
    }

    /** Daftar pola serangan milik boss ini. */
    protected abstract List<AttackPattern> createAttackPatterns();

    // ------------------------------------------------------------ siklus serangan

    @Override
    protected void onUpdate(double deltaTime) {
        updateVulnerability(deltaTime);

        switch (state) {
            case IDLE -> {
                stateTimer -= deltaTime;
                if (stateTimer <= 0.0) {
                    startWarning();
                }
            }
            case WARNING -> {
                stateTimer -= deltaTime;
                if (stateTimer <= 0.0) {
                    activateAttack();
                }
            }
            case ATTACKING -> {
                attackElapsed += deltaTime;
                double duration = attackPattern.getDuration(currentPhase);
                if (attackElapsed >= duration) {
                    finishAttack();
                } else {
                    refreshActiveTiles(duration);
                    hitPlayerIfInArea();
                }
            }
            case COOLDOWN -> {
                stateTimer -= deltaTime;
                if (stateTimer <= 0.0) {
                    startWarning();
                }
            }
        }
    }

    protected void startWarning() {
        Player player = world.getPlayer();
        lockedTarget = player.getPosition();
        faceTowards(lockedTarget);

        AttackContext ctx = new AttackContext(this, player, lockedTarget,
                world.getCurrentMap(), currentPhase, random);
        attackPattern = selectAttackPattern(ctx);
        lockedTiles = List.copyOf(attackPattern.computeTargetTiles(ctx));
        warningTiles = lockedTiles;
        activeTiles = List.of();

        state = BossState.WARNING;
        stateTimer = WARNING_DURATION;
    }

    /** Pilih acak dari pola yang bisa dipakai, hindari mengulang pola sebelumnya. */
    protected AttackPattern selectAttackPattern(AttackContext ctx) {
        List<AttackPattern> candidates = new ArrayList<>();
        for (AttackPattern pattern : attackPatterns) {
            if (pattern.canUse(ctx)) {
                candidates.add(pattern);
            }
        }
        if (candidates.isEmpty()) {
            candidates.addAll(attackPatterns);
        }
        if (candidates.size() > 1) {
            candidates.remove(lastAttackPattern);
        }
        return candidates.get(random.nextInt(candidates.size()));
    }

    protected void activateAttack() {
        state = BossState.ATTACKING;
        attackElapsed = 0.0;
        attackActivation = new DamageActivation(); // satu aktivasi = maksimal satu damage
        warningTiles = List.of();
        refreshActiveTiles(attackPattern.getDuration(currentPhase));
        hitPlayerIfInArea();
    }

    protected void finishAttack() {
        lastAttackPattern = attackPattern;
        activeTiles = List.of();
        lockedTiles = List.of();
        attackActivation = null;
        enterCooldown();
    }

    protected void enterCooldown() {
        state = BossState.COOLDOWN;
        stateTimer = COOLDOWN_DURATION;
        if (lastAttackPattern != null && lastAttackPattern.triggersVulnerability()) {
            vulnerable = true;
            vulnerableTimer = VULNERABLE_DURATION;
        }
    }

    private void refreshActiveTiles(double duration) {
        activeTiles = List.copyOf(attackPattern.getActiveTiles(lockedTiles, attackElapsed, duration));
    }

    private void hitPlayerIfInArea() {
        Player player = world.getPlayer();
        if (attackActivation != null && activeTiles.contains(player.getPosition())) {
            player.takeDamage(attackActivation, world);
        }
    }

    private void updateVulnerability(double deltaTime) {
        if (!vulnerable) {
            return;
        }
        vulnerableTimer -= deltaTime;
        if (vulnerableTimer <= 0.0) {
            vulnerable = false;
            vulnerableTimer = 0.0;
        }
    }

    /** Hadapkan boss ke arah target (sumbu dengan selisih terbesar). */
    protected void faceTowards(Position target) {
        int dx = target.x() - position.x();
        int dy = target.y() - position.y();
        if (dx == 0 && dy == 0) {
            return;
        }
        if (Math.abs(dx) >= Math.abs(dy)) {
            direction = dx > 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            direction = dy > 0 ? Direction.DOWN : Direction.UP;
        }
    }

    // ------------------------------------------------------------ damage & fase

    @Override
    public boolean canBeDamaged() {
        return active && vulnerable;
    }

    @Override
    protected void onDamaged(int amount) {
        checkPhaseTransition();
    }

    protected void checkPhaseTransition() {
        if (currentPhase == 1 && health > 0 && health <= getPhaseTwoThreshold()) {
            currentPhase = 2;
            onEnterPhaseTwo();
        }
    }

    protected int getPhaseTwoThreshold() {
        return maxHealth / 2;
    }

    /** Hook saat masuk fase 2. */
    protected void onEnterPhaseTwo() {
    }

    @Override
    protected void deactivate() {
        super.deactivate();
        vulnerable = false;
        warningTiles = List.of();
        activeTiles = List.of();
        lockedTiles = List.of();
    }

    // ------------------------------------------------------------ akses (dibaca Renderer)

    public boolean isAttackActiveAt(Position tile) {
        return active && state == BossState.ATTACKING && activeTiles.contains(tile);
    }

    public boolean isWarningAt(Position tile) {
        return active && state == BossState.WARNING && warningTiles.contains(tile);
    }

    public List<Position> getWarningTiles() { return warningTiles; }
    public List<Position> getActiveAttackTiles() { return activeTiles; }
    public int getMaxHealth() { return maxHealth; }
    public int getCurrentPhase() { return currentPhase; }
    public BossState getState() { return state; }
    public boolean isVulnerable() { return vulnerable; }
    public double getVulnerableTimeLeft() { return vulnerableTimer; }
    public AttackPattern getCurrentAttackPattern() { return attackPattern; }
}
