package de.keksuccino.spiffyhud.customization.elements.minimap;

import de.keksuccino.fancymenu.customization.placeholder.PlaceholderParser;
import de.keksuccino.fancymenu.util.SerializationHelper;
import de.keksuccino.fancymenu.util.rendering.DrawableColor;
import de.keksuccino.fancymenu.util.resource.ResourceSupplier;
import de.keksuccino.fancymenu.util.resource.resources.texture.ITexture;
import de.keksuccino.spiffyhud.customization.marker.MarkerData;
import de.keksuccino.spiffyhud.customization.marker.MarkerStorage;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Collects what a minimap shows on top of the terrain: mobs, other players and world markers.<br>
 * Looking for entities and reading markers costs more than drawing them, so the lists only get collected a few times per second.
 * Positions of entities get read every frame, so they move smoothly.
 */
final class MinimapPointsOfInterest {

    private static final long ENTITY_REFRESH_MILLIS = 100L;
    private static final long MARKER_REFRESH_MILLIS = 250L;
    private static final int MAX_MOBS = 160;
    private static final int MAX_PLAYERS = 64;
    /** Entities farther above or below the player than this don't show up, so caves full of mobs don't cover the surface map. */
    static final double VERTICAL_RANGE = 32.0D;

    final List<Mob> hostileMobs = new ArrayList<>();
    final List<Mob> passiveMobs = new ArrayList<>();
    final List<Player> players = new ArrayList<>();
    final List<Marker> markers = new ArrayList<>();
    private long lastEntityRefresh = 0L;
    private long lastMarkerRefresh = 0L;

    /**
     * Collects the entities again if the last time was long enough ago.
     */
    void refreshEntities(@NotNull ClientLevel level, @NotNull Player self, double radiusBlocks, boolean hostile, boolean passive, boolean otherPlayers) {
        long now = System.currentTimeMillis();
        if ((now - this.lastEntityRefresh) < ENTITY_REFRESH_MILLIS) return;
        this.lastEntityRefresh = now;
        this.hostileMobs.clear();
        this.passiveMobs.clear();
        this.players.clear();
        if (hostile || passive) {
            AABB area = self.getBoundingBox().inflate(radiusBlocks, VERTICAL_RANGE, radiusBlocks);
            for (Mob mob : level.getEntitiesOfClass(Mob.class, area, mob -> mob.isAlive() && !mob.isInvisible())) {
                boolean isHostile = (mob.getType().getCategory() == MobCategory.MONSTER);
                if (isHostile && hostile && (this.hostileMobs.size() < MAX_MOBS)) this.hostileMobs.add(mob);
                if (!isHostile && passive && (this.passiveMobs.size() < MAX_MOBS)) this.passiveMobs.add(mob);
            }
        }
        if (otherPlayers) {
            for (Player player : level.players()) {
                if ((player == self) || player.isSpectator() || player.isInvisible()) continue;
                if (Math.abs(player.getY() - self.getY()) > VERTICAL_RANGE) continue;
                this.players.add(player);
                if (this.players.size() >= MAX_PLAYERS) break;
            }
        }
    }

    void clearEntities() {
        this.hostileMobs.clear();
        this.passiveMobs.clear();
        this.players.clear();
        this.lastEntityRefresh = 0L;
    }

    /**
     * Reads the markers of the element again if the last time was long enough ago. Markers can have placeholders in their colors and positions.
     */
    void refreshMarkers(@NotNull String markerGroup, int fallbackColor) {
        long now = System.currentTimeMillis();
        if ((now - this.lastMarkerRefresh) < MARKER_REFRESH_MILLIS) return;
        this.lastMarkerRefresh = now;
        this.markers.clear();
        for (MarkerData data : MarkerStorage.getMarkers(markerGroup)) {
            int color = fallbackColor;
            String rawColor = data.getColor();
            if ((rawColor != null) && !rawColor.isBlank()) {
                DrawableColor parsed = DrawableColor.of(PlaceholderParser.replacePlaceholders(rawColor).trim());
                if (parsed != DrawableColor.EMPTY) color = parsed.getColorInt();
            }
            ResourceSupplier<ITexture> texture = SerializationHelper.INSTANCE.deserializeImageResourceSupplier(data.getDotTexture());
            this.markers.add(new Marker(data.getResolvedMarkerPosX(), data.getResolvedMarkerPosZ(), color, texture));
        }
    }

    void clearMarkers() {
        this.markers.clear();
        this.lastMarkerRefresh = 0L;
    }

    record Marker(double x, double z, int color, @Nullable ResourceSupplier<ITexture> texture) {
    }

}
