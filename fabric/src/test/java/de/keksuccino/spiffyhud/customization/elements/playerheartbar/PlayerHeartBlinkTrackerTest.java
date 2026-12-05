package de.keksuccino.spiffyhud.customization.elements.playerheartbar;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.keksuccino.spiffyhud.customization.elements.playerheartbar.PlayerHeartHealthBarElement.HeartTextureKind;
import de.keksuccino.spiffyhud.customization.elements.playerheartbar.PlayerHeartHealthBarElement.HeartVisualStyle;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static de.keksuccino.spiffyhud.customization.elements.playerheartbar.PlayerHeartBlinkTracker.BLINK_DURATION_MS;
import static de.keksuccino.spiffyhud.customization.elements.playerheartbar.PlayerHeartBlinkTracker.BLINK_INTERVAL_MS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerHeartBlinkTrackerTest {

    private static final int BASE_HEART_SLOTS = 10;
    private static final long START_MS = 100_000L;
    private static final long LOSS_MS = START_MS + 50L;

    /**
     * Health goes from 17 to 13, so heart 6 goes from full to half, heart 7 from full to empty and heart 8 from half to empty.
     * Hearts 0 to 5 stay full, heart 9 was empty before.
     */
    private static PlayerHeartBlinkTracker trackerAfterLoss() {
        PlayerHeartBlinkTracker tracker = new PlayerHeartBlinkTracker();
        tracker.update(17.0F, BASE_HEART_SLOTS, true, START_MS);
        tracker.update(13.0F, BASE_HEART_SLOTS, true, LOSS_MS);
        return tracker;
    }

    @Test
    void heartsShowNormalTexturesWhileHealthStaysTheSame() {
        PlayerHeartBlinkTracker tracker = new PlayerHeartBlinkTracker();
        tracker.update(13.0F, BASE_HEART_SLOTS, true, START_MS);
        tracker.update(13.0F, BASE_HEART_SLOTS, true, LOSS_MS);
        assertEquals(HeartTextureKind.FULL, tracker.resolveBaseTexture(5, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
        assertEquals(HeartTextureKind.HALF, tracker.resolveBaseTexture(6, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(7, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
    }

    @Test
    void firstUpdateOnlyRecordsHealth() {
        PlayerHeartBlinkTracker tracker = new PlayerHeartBlinkTracker();
        tracker.update(13.0F, BASE_HEART_SLOTS, true, START_MS);
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(9, 13.0F, HeartVisualStyle.NORMAL, START_MS));
    }

    @Test
    void lostHeartsShowBlinkingTextureOfPreviousStateInHighlightPhase() {
        PlayerHeartBlinkTracker tracker = trackerAfterLoss();
        assertEquals(HeartTextureKind.FULL, tracker.resolveBaseTexture(5, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
        assertEquals(HeartTextureKind.FULL_BLINKING, tracker.resolveBaseTexture(6, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
        assertEquals(HeartTextureKind.FULL_BLINKING, tracker.resolveBaseTexture(7, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
        assertEquals(HeartTextureKind.HALF_BLINKING, tracker.resolveBaseTexture(8, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
        assertEquals(HeartTextureKind.EMPTY_BLINKING, tracker.resolveBaseTexture(9, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
    }

    @Test
    void heartsShowCurrentStateBetweenHighlightPhases() {
        PlayerHeartBlinkTracker tracker = trackerAfterLoss();
        long offPhase = LOSS_MS + BLINK_INTERVAL_MS;
        assertEquals(HeartTextureKind.HALF, tracker.resolveBaseTexture(6, 13.0F, HeartVisualStyle.NORMAL, offPhase));
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(7, 13.0F, HeartVisualStyle.NORMAL, offPhase));
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(9, 13.0F, HeartVisualStyle.NORMAL, offPhase));
        long nextHighlightPhase = LOSS_MS + (2 * BLINK_INTERVAL_MS);
        assertEquals(HeartTextureKind.FULL_BLINKING, tracker.resolveBaseTexture(7, 13.0F, HeartVisualStyle.NORMAL, nextHighlightPhase));
        assertEquals(HeartTextureKind.EMPTY_BLINKING, tracker.resolveBaseTexture(9, 13.0F, HeartVisualStyle.NORMAL, nextHighlightPhase));
    }

    @Test
    void blinkEndsAfterBlinkDuration() {
        PlayerHeartBlinkTracker tracker = trackerAfterLoss();
        // Highlight phases start at even multiples of the interval, so these are the last one before and the first one after the end
        long lastHighlightMs = LOSS_MS + (((BLINK_DURATION_MS - 1L) / (2L * BLINK_INTERVAL_MS)) * 2L * BLINK_INTERVAL_MS);
        long highlightAfterEndMs = lastHighlightMs + (2L * BLINK_INTERVAL_MS);
        assertEquals(HeartTextureKind.FULL_BLINKING, tracker.resolveBaseTexture(7, 13.0F, HeartVisualStyle.NORMAL, lastHighlightMs));
        assertEquals(HeartTextureKind.EMPTY_BLINKING, tracker.resolveBaseTexture(9, 13.0F, HeartVisualStyle.NORMAL, lastHighlightMs));
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(7, 13.0F, HeartVisualStyle.NORMAL, highlightAfterEndMs));
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(9, 13.0F, HeartVisualStyle.NORMAL, highlightAfterEndMs));
        tracker.update(13.0F, BASE_HEART_SLOTS, true, highlightAfterEndMs);
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(7, 13.0F, HeartVisualStyle.NORMAL, highlightAfterEndMs));
    }

    @Test
    void gainingHealthStopsBlink() {
        PlayerHeartBlinkTracker tracker = trackerAfterLoss();
        long healMs = LOSS_MS + 10L;
        tracker.update(15.0F, BASE_HEART_SLOTS, true, healMs);
        assertEquals(HeartTextureKind.HALF, tracker.resolveBaseTexture(7, 15.0F, HeartVisualStyle.NORMAL, healMs));
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(9, 15.0F, HeartVisualStyle.NORMAL, healMs));
    }

    @Test
    void disabledBlinkNeverBlinks() {
        PlayerHeartBlinkTracker tracker = new PlayerHeartBlinkTracker();
        tracker.update(17.0F, BASE_HEART_SLOTS, false, START_MS);
        tracker.update(13.0F, BASE_HEART_SLOTS, false, LOSS_MS);
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(7, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(9, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
    }

    @Test
    void disablingBlinkStopsRunningBlink() {
        PlayerHeartBlinkTracker tracker = trackerAfterLoss();
        tracker.update(13.0F, BASE_HEART_SLOTS, false, LOSS_MS);
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(7, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(9, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
    }

    @Test
    void newLossRestartsBlinkWithHighlightPhase() {
        PlayerHeartBlinkTracker tracker = trackerAfterLoss();
        long secondLossMs = LOSS_MS + BLINK_INTERVAL_MS;
        tracker.update(11.0F, BASE_HEART_SLOTS, true, secondLossMs);
        // Heart 5 lost half of its health in the second loss, heart 7 still blinks from the first one
        assertEquals(HeartTextureKind.FULL_BLINKING, tracker.resolveBaseTexture(5, 11.0F, HeartVisualStyle.NORMAL, secondLossMs));
        assertEquals(HeartTextureKind.FULL_BLINKING, tracker.resolveBaseTexture(7, 11.0F, HeartVisualStyle.NORMAL, secondLossMs));
        assertEquals(HeartTextureKind.FULL, tracker.resolveBaseTexture(4, 11.0F, HeartVisualStyle.NORMAL, secondLossMs));
    }

    @Test
    void lossWithoutLostHeartsDoesNotBlink() {
        PlayerHeartBlinkTracker tracker = new PlayerHeartBlinkTracker();
        // Health above the visible hearts changes no heart
        tracker.update(30.0F, BASE_HEART_SLOTS, true, START_MS);
        tracker.update(25.0F, BASE_HEART_SLOTS, true, LOSS_MS);
        assertEquals(HeartTextureKind.FULL, tracker.resolveBaseTexture(9, 25.0F, HeartVisualStyle.NORMAL, LOSS_MS));
        tracker.registerLoss(13.0F, 13.0F, BASE_HEART_SLOTS, LOSS_MS);
        assertEquals(HeartTextureKind.EMPTY, tracker.resolveBaseTexture(9, 13.0F, HeartVisualStyle.NORMAL, LOSS_MS));
    }

    @Test
    void blinkUsesTexturesOfCurrentStyle() {
        PlayerHeartBlinkTracker tracker = trackerAfterLoss();
        assertEquals(HeartTextureKind.WITHER_FULL_BLINKING, tracker.resolveBaseTexture(7, 13.0F, HeartVisualStyle.WITHER, LOSS_MS));
        assertEquals(HeartTextureKind.POISON_HALF_BLINKING, tracker.resolveBaseTexture(8, 13.0F, HeartVisualStyle.POISON, LOSS_MS));
        assertEquals(HeartTextureKind.FROZEN_FULL, tracker.resolveBaseTexture(5, 13.0F, HeartVisualStyle.FROZEN, LOSS_MS));
        assertEquals(HeartTextureKind.EMPTY_BLINKING, tracker.resolveBaseTexture(9, 13.0F, HeartVisualStyle.BURNING, LOSS_MS));
    }

    @Test
    void everyBlinkingTextureBelongsToTheMatchingNormalTexture() {
        for (HeartVisualStyle style : HeartVisualStyle.values()) {
            for (float fill : new float[] { 0.0F, 1.0F, 2.0F }) {
                HeartTextureKind normal = style.getTexture(fill, false);
                HeartTextureKind blinking = style.getTexture(fill, true);
                assertFalse(normal.isBlinking(), style + " " + fill);
                assertTrue(blinking.isBlinking(), style + " " + fill);
                assertSame(normal, blinking.getNormalVariant(), style + " " + fill);
            }
        }
        for (HeartTextureKind kind : HeartTextureKind.values()) {
            if (kind.isBlinking()) {
                assertNotNull(kind.getNormalVariant());
                assertFalse(kind.getNormalVariant().isBlinking(), kind.name());
                assertEquals(kind.getNormalVariant().isEmptyHeart(), kind.isEmptyHeart(), kind.name());
            } else {
                assertNull(kind.getNormalVariant(), kind.name());
            }
        }
    }

    @Test
    void everyTextureKindHasTranslation() throws Exception {
        try (InputStream in = PlayerHeartBlinkTrackerTest.class.getResourceAsStream("/assets/spiffyhud/lang/en_us.json")) {
            assertNotNull(in);
            JsonObject lang = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (HeartTextureKind kind : HeartTextureKind.values()) {
                assertTrue(lang.has(kind.getTranslationKey()), kind.getTranslationKey());
            }
        }
    }

}
