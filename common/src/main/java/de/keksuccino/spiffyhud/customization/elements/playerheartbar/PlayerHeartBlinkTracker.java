package de.keksuccino.spiffyhud.customization.elements.playerheartbar;

import de.keksuccino.spiffyhud.customization.elements.playerheartbar.PlayerHeartHealthBarElement.HeartTextureKind;
import de.keksuccino.spiffyhud.customization.elements.playerheartbar.PlayerHeartHealthBarElement.HeartVisualStyle;
import org.jetbrains.annotations.NotNull;
import java.util.HashMap;
import java.util.Map;

/**
 * Tracks the hearts of a {@link PlayerHeartHealthBarElement} that blink after the player lost health,
 * and picks the texture each base heart shows while the bar blinks.<br><br>
 *
 * Works like the vanilla health bar: in every highlight phase of a blink, lost hearts show the blinking texture of what
 * they were before the loss, and empty hearts show the blinking empty heart. Hearts that still have all their health
 * keep their normal texture. Between the highlight phases and after the blink, every heart shows its normal texture.
 */
final class PlayerHeartBlinkTracker {

    static final long BLINK_DURATION_MS = 650L;
    static final long BLINK_INTERVAL_MS = 120L;
    private static final float HEALTH_CHANGE_THRESHOLD = 0.01F;

    private final Map<Integer, BlinkState> activeBlinkSlots = new HashMap<>();
    private float lastRecordedHealth = -1.0F;
    private long blinkStartTimeMs = 0L;
    private long blinkEndTimeMs = 0L;

    /**
     * Compares the health to the one of the last update and lets the hearts blink that lost health since then.
     * Gaining health stops the blink.
     */
    void update(float currentHealth, int baseHeartSlots, boolean blinkEnabled, long now) {

        this.activeBlinkSlots.values().removeIf(state -> now >= state.endTimeMs());

        if (!blinkEnabled || (baseHeartSlots <= 0)) {
            this.stopBlinking();
            this.lastRecordedHealth = currentHealth;
            return;
        }

        if (this.lastRecordedHealth < 0.0F) {
            this.lastRecordedHealth = currentHealth;
            return;
        }

        if (currentHealth < this.lastRecordedHealth - HEALTH_CHANGE_THRESHOLD) {
            this.registerLoss(this.lastRecordedHealth, currentHealth, baseHeartSlots, now);
        } else if (currentHealth > this.lastRecordedHealth + HEALTH_CHANGE_THRESHOLD) {
            this.stopBlinking();
        }
        this.lastRecordedHealth = currentHealth;

    }

    /**
     * Lets every base heart blink that has less health at {@code currentHealth} than it had at {@code previousHealth}.
     */
    void registerLoss(float previousHealth, float currentHealth, int baseHeartSlots, long now) {
        boolean anyHeartLost = false;
        for (int slot = 0; slot < baseHeartSlots; slot++) {
            float previousFill = fillForSlot(previousHealth, slot);
            if (previousFill > fillForSlot(currentHealth, slot) + HEALTH_CHANGE_THRESHOLD) {
                this.activeBlinkSlots.put(slot, new BlinkState(previousFill, now + BLINK_DURATION_MS));
                anyHeartLost = true;
            }
        }
        if (anyHeartLost) {
            this.blinkStartTimeMs = now;
            this.blinkEndTimeMs = now + BLINK_DURATION_MS;
        }
    }

    @NotNull
    HeartTextureKind resolveBaseTexture(int slot, float currentHealth, @NotNull HeartVisualStyle style, long now) {
        float currentFill = fillForSlot(currentHealth, slot);
        if (this.isHighlightPhase(now)) {
            BlinkState blink = this.activeBlinkSlots.get(slot);
            if ((blink != null) && (now < blink.endTimeMs())) {
                return style.getTexture(blink.previousFill(), true);
            }
            if (currentFill <= 0.0F) {
                return style.getTexture(0.0F, true);
            }
        }
        return style.getTexture(currentFill, false);
    }

    private boolean isHighlightPhase(long now) {
        if (now >= this.blinkEndTimeMs) {
            return false;
        }
        // Every blink starts with a highlight phase, so the loss is visible right away
        return ((now - this.blinkStartTimeMs) / BLINK_INTERVAL_MS) % 2L == 0L;
    }

    private void stopBlinking() {
        this.activeBlinkSlots.clear();
        this.blinkEndTimeMs = 0L;
    }

    private static float fillForSlot(float health, int slot) {
        return Math.max(0.0F, Math.min(2.0F, health - (slot * 2.0F)));
    }

    private record BlinkState(float previousFill, long endTimeMs) {
    }

}
