package nangorblast.player;

public class DamageActivation {
   private boolean damageApplied;

    boolean markDamageApplied() {
        if (damageApplied) {
            return false;
        }
        damageApplied = true;
        return true;
    }
}
