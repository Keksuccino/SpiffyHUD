package de.keksuccino.spiffyhud.customization.elements.minimap;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Vector3f;
import de.keksuccino.fancymenu.util.properties.Property;
import de.keksuccino.fancymenu.util.resource.ResourceSupplier;
import de.keksuccino.fancymenu.util.resource.resources.texture.ITexture;
import de.keksuccino.spiffyhud.compat.xaerominimap.XaeroMinimapCompat;
import de.keksuccino.spiffyhud.compat.xaerominimap.XaeroWaypoint;
import de.keksuccino.spiffyhud.util.death.DeathPointStorage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import de.keksuccino.fancymenu.util.rendering.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Draws a {@link MinimapElement}: the background of the map, the terrain, mobs and players, the frame, markers, the player arrow and the cardinal directions.
 */
final class MinimapRenderer {

    /** Entities this far above or below the player get drawn fainter, so it's clear they are not on the same level. */
    private static final double FAINT_HEIGHT_DIFFERENCE = 8.0D;
    private static final float FAINT_ALPHA = 0.5F;
    private static final String[] DIRECTION_KEYS = {"north", "east", "south", "west"};
    private static final double[][] DIRECTION_VECTORS = {{0.0D, -1.0D}, {1.0D, 0.0D}, {0.0D, 1.0D}, {-1.0D, 0.0D}};
    /** North gets drawn last, so it is on top where badges overlap on small maps. */
    private static final int[] DIRECTION_DRAW_ORDER = {2, 1, 3, 0};
    /** The color of world markers that got no color of their own. */
    private static final int DEFAULT_MARKER_COLOR = 0xFFFFAA00;
    /** Positions of the demo entities, relative to the center of the demo terrain, for minimaps without a world. */
    private static final double[][] DEMO_HOSTILE = {{14.5D, -9.5D}, {-22.5D, 17.5D}};
    private static final double[][] DEMO_PASSIVE = {{-11.5D, -18.5D}, {19.5D, 21.5D}, {24.5D, 15.5D}};
    private static final double[][] DEMO_PLAYERS = {{-26.5D, -4.5D}};
    private static final double[] DEMO_DEATH_POINT = {6.5D, 26.5D};
    /** Waypoints of Xaero's Minimap for minimaps without a world, while Xaero's Minimap is installed. The second one is far away, so it sticks to the edge. */
    private static final List<XaeroWaypoint> DEMO_XAERO_WAYPOINTS = List.of(new XaeroWaypoint(-14.5D, 12.5D, "A", 0xFF55FF55), new XaeroWaypoint(-207.5D, -119.5D, "B", 0xFFFFAA00));
    private static final int XAERO_WAYPOINT_MIN_INNER_WIDTH = 7;
    private static final int XAERO_WAYPOINT_INNER_HEIGHT = 9;
    /** The shade and the highlight of waypoints match the 'M' and 'H' pixels of the icons in {@link MinimapIconAtlas}. */
    private static final int XAERO_WAYPOINT_SHADE = 0xB4;
    private static final int XAERO_WAYPOINT_HIGHLIGHT = 0x99FFFFFF;

    private MinimapRenderer() {
    }

    static void render(@NotNull GuiGraphics graphics, @NotNull MinimapElement element, int x, int y, int width, int height, float partial) {

        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Player player = minecraft.player;
        boolean live = (level != null) && (player != null);
        float opacity = Mth.clamp(element.opacity, 0.0F, 1.0F);
        if (opacity <= 0.0F) return;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        MinimapDesign design = element.getDesign();
        ITexture customFrame = resolveTexture(element.frameTexture.get());
        boolean paintFrame = (customFrame == null);
        int inset = paintFrame ? design.frameThickness : Mth.clamp(element.frameTextureInset.getInteger(), 0, Math.min(width, height) / 2);
        MinimapTextures.FrameTexture frame = MinimapTextures.getFrame(width, height, element.getShape(), design, inset, paintFrame);
        MinimapFrameArt art = frame.art();
        MinimapTextures.IconTexture icons = MinimapTextures.getIcons(design);
        Colors colors = Colors.of(element, opacity);
        float iconScale = Mth.clamp(element.iconScale.getFloat(), 0.25F, 8.0F);

        double worldX;
        double worldZ;
        float yaw;
        if (live) {
            worldX = Mth.lerp(partial, player.xo, player.getX());
            worldZ = Mth.lerp(partial, player.zo, player.getZ());
            yaw = player.getViewYRot(partial);
        } else {
            // The demo terrain turns slowly, so the editor shows how a map that turns with the player looks
            worldX = 0.5D;
            worldZ = 0.5D;
            yaw = (float) ((System.currentTimeMillis() % 30000L) / 30000.0D * 360.0D);
        }
        float rotation = MinimapView.mapRotationDegrees(yaw, element.rotateWithPlayer.getBoolean());
        float pixelsPerBlock = MinimapView.limitZoom(element.zoom.getFloat(), art.getMaxMapRadius(), MinimapTerrainCache.MAX_VIEW_RADIUS);
        MinimapView view = new MinimapView(x + art.getMapCenterX(), y + art.getMapCenterY(), worldX, worldZ, pixelsPerBlock, rotation);
        float radiusBlocks = art.getMaxMapRadius() / pixelsPerBlock;

        MinimapTerrainCache.INSTANCE.request(radiusBlocks);
        MinimapTerrainCache.INSTANCE.prepareTexture();

        blitLayer(graphics, frame, MinimapFrameArt.LAYER_BACKGROUND, x, y, colors.mapBackground());
        float[] quads = view.buildTerrainQuads(art, x, y, MinimapTerrainCache.SIZE, MinimapView.toTextureCoordinate(worldX, MinimapTerrainCache.SIZE), MinimapView.toTextureCoordinate(worldZ, MinimapTerrainCache.SIZE));
        MinimapMapDrawer.drawTerrain(graphics, quads, x, y, width, height, colors.mapTint());

        // Mobs and players get covered by the frame where they reach into it, so they get drawn before it
        if (live) {
            element.pointsOfInterest.refreshEntities(level, player, radiusBlocks, element.showHostileMobs.getBoolean(), element.showPassiveMobs.getBoolean(), element.showPlayers.getBoolean());
            drawEntities(graphics, icons, art, view, x, y, element.pointsOfInterest.passiveMobs, MinimapIconAtlas.Icon.DOT, element.passiveMobsTexture.get(), colors.passiveMobs(), colors, iconScale, player, partial);
            drawEntities(graphics, icons, art, view, x, y, element.pointsOfInterest.hostileMobs, MinimapIconAtlas.Icon.DOT, element.hostileMobsTexture.get(), colors.hostileMobs(), colors, iconScale, player, partial);
            drawEntities(graphics, icons, art, view, x, y, element.pointsOfInterest.players, MinimapIconAtlas.Icon.PLAYER, element.playersTexture.get(), colors.players(), colors, iconScale, player, partial);
        } else {
            element.pointsOfInterest.clearEntities();
            if (element.showPassiveMobs.getBoolean()) drawDemoEntities(graphics, icons, art, view, x, y, DEMO_PASSIVE, MinimapIconAtlas.Icon.DOT, element.passiveMobsTexture.get(), colors.passiveMobs(), colors, iconScale);
            if (element.showHostileMobs.getBoolean()) drawDemoEntities(graphics, icons, art, view, x, y, DEMO_HOSTILE, MinimapIconAtlas.Icon.DOT, element.hostileMobsTexture.get(), colors.hostileMobs(), colors, iconScale);
            if (element.showPlayers.getBoolean()) drawDemoEntities(graphics, icons, art, view, x, y, DEMO_PLAYERS, MinimapIconAtlas.Icon.PLAYER, element.playersTexture.get(), colors.players(), colors, iconScale);
        }

        if (paintFrame) {
            blitLayer(graphics, frame, MinimapFrameArt.LAYER_BODY, x, y, colors.frame());
            blitLayer(graphics, frame, MinimapFrameArt.LAYER_SHADE, x, y, colors.white());
            blitLayer(graphics, frame, MinimapFrameArt.LAYER_OUTLINE, x, y, colors.frameOutline());
            blitLayer(graphics, frame, MinimapFrameArt.LAYER_DETAIL, x, y, colors.frameDetail());
        } else {
            ResourceLocation location = customFrame.getResourceLocation();
            if (location != null) blit(graphics, location, x, y, 0.0F, 0.0F, width, height, width, height, colors.white());
        }

        // Waypoints, markers and the death point stay visible at the edge of the map when they are farther away than the map reaches.
        // Waypoints of Xaero's Minimap come first, so the markers and the death point of the layout stay on top of them.
        if (element.showXaeroWaypoints.getBoolean()) {
            drawXaeroWaypoints(graphics, art, view, live, design != MinimapDesign.VANILLA, colors, iconScale, opacity);
        }
        if (element.showWorldMarkers.getBoolean()) {
            element.pointsOfInterest.refreshMarkers(element.getMarkerGroupKey(), DEFAULT_MARKER_COLOR);
            for (MinimapPointsOfInterest.Marker marker : element.pointsOfInterest.markers) {
                drawClampedIcon(graphics, icons, art, view, x, y, marker.x(), marker.z(), MinimapIconAtlas.Icon.MARKER, marker.texture(), applyOpacity(marker.color(), opacity), colors, iconScale);
            }
        } else {
            element.pointsOfInterest.clearMarkers();
        }
        if (element.showDeathPoint.getBoolean()) {
            double[] deathPoint = live ? getDeathPoint(level) : DEMO_DEATH_POINT;
            if (deathPoint != null) {
                drawClampedIcon(graphics, icons, art, view, x, y, deathPoint[0], deathPoint[1], MinimapIconAtlas.Icon.DEATH_POINT, element.deathPointTexture.get(), colors.deathPoint(), colors, iconScale);
            }
        }

        float arrowRotation = MinimapView.arrowRotationDegrees(yaw, rotation);
        drawIcon(graphics, icons, MinimapIconAtlas.Icon.ARROW, element.playerArrowTexture.get(), view.centerX, view.centerY, iconScale, arrowRotation, colors.playerArrow(), colors);

        drawCardinalDirections(graphics, element, icons, art, view, x, y, colors, iconScale);

    }

    private static void drawEntities(@NotNull GuiGraphics graphics, @NotNull MinimapTextures.IconTexture icons, @NotNull MinimapFrameArt art, @NotNull MinimapView view, int x, int y, @NotNull List<? extends Entity> entities, @NotNull MinimapIconAtlas.Icon icon, @Nullable ResourceSupplier<ITexture> texture, int color, @NotNull Colors colors, float iconScale, @NotNull Player player, float partial) {
        if (entities.isEmpty()) return;
        double playerY = Mth.lerp(partial, player.yo, player.getY());
        int faintColor = applyOpacity(color, FAINT_ALPHA);
        for (Entity entity : entities) {
            double entityX = Mth.lerp(partial, entity.xo, entity.getX());
            double entityZ = Mth.lerp(partial, entity.zo, entity.getZ());
            float screenX = view.toScreenX(entityX, entityZ);
            float screenY = view.toScreenY(entityX, entityZ);
            if (!art.isInsideMap(Mth.floor(screenX - x), Mth.floor(screenY - y))) continue;
            boolean faint = Math.abs(Mth.lerp(partial, entity.yo, entity.getY()) - playerY) > FAINT_HEIGHT_DIFFERENCE;
            drawIcon(graphics, icons, icon, texture, screenX, screenY, iconScale, 0.0F, faint ? faintColor : color, colors);
        }
    }

    private static void drawDemoEntities(@NotNull GuiGraphics graphics, @NotNull MinimapTextures.IconTexture icons, @NotNull MinimapFrameArt art, @NotNull MinimapView view, int x, int y, double @NotNull [] @NotNull [] positions, @NotNull MinimapIconAtlas.Icon icon, @Nullable ResourceSupplier<ITexture> texture, int color, @NotNull Colors colors, float iconScale) {
        for (double[] position : positions) {
            float screenX = view.toScreenX(position[0], position[1]);
            float screenY = view.toScreenY(position[0], position[1]);
            if (!art.isInsideMap(Mth.floor(screenX - x), Mth.floor(screenY - y))) continue;
            drawIcon(graphics, icons, icon, texture, screenX, screenY, iconScale, 0.0F, color, colors);
        }
    }

    private static void drawClampedIcon(@NotNull GuiGraphics graphics, @NotNull MinimapTextures.IconTexture icons, @NotNull MinimapFrameArt art, @NotNull MinimapView view, int x, int y, double worldX, double worldZ, @NotNull MinimapIconAtlas.Icon icon, @Nullable ResourceSupplier<ITexture> texture, int color, @NotNull Colors colors, float iconScale) {
        float offsetX = view.toScreenX(worldX, worldZ) - view.centerX;
        float offsetY = view.toScreenY(worldX, worldZ) - view.centerY;
        float margin = Math.max(icons.atlas().getIconWidth(icon), icons.atlas().getIconHeight(icon)) * iconScale / 2.0F;
        float[] clamped = art.clampToMapEdge(offsetX, offsetY, margin);
        drawIcon(graphics, icons, icon, texture, view.centerX + clamped[0], view.centerY + clamped[1], iconScale, 0.0F, color, colors);
    }

    @Nullable
    private static double[] getDeathPoint(@NotNull ClientLevel level) {
        DeathPointStorage.StoredDeathPoint point = DeathPointStorage.get();
        if ((point == null) || !point.dimensionMatches(level)) return null;
        return new double[]{point.getX(), point.getZ()};
    }

    /**
     * Draws the waypoints of Xaero's Minimap the way Xaero's Minimap shows them: a box in the waypoint color with the symbol of the waypoint in it.
     * Far waypoints get drawn first, so near ones are on top where they overlap.
     */
    private static void drawXaeroWaypoints(@NotNull GuiGraphics graphics, @NotNull MinimapFrameArt art, @NotNull MinimapView view, boolean live, boolean roundCorners, @NotNull Colors colors, float iconScale, float opacity) {
        if (!XaeroMinimapCompat.isLoaded()) return;
        List<XaeroWaypoint> waypoints = live ? XaeroMinimapCompat.getWaypoints() : DEMO_XAERO_WAYPOINTS;
        if (waypoints.isEmpty()) return;
        List<XaeroWaypoint> farToNear = new ArrayList<>(waypoints);
        farToNear.sort(Comparator.comparingDouble((XaeroWaypoint waypoint) -> distanceSquared(view, waypoint)).reversed());
        Font font = Minecraft.getInstance().font;
        for (XaeroWaypoint waypoint : farToNear) {
            drawXaeroWaypoint(graphics, font, art, view, waypoint, roundCorners, colors, iconScale, opacity);
        }
    }

    private static double distanceSquared(@NotNull MinimapView view, @NotNull XaeroWaypoint waypoint) {
        double offsetX = waypoint.x() - view.worldX;
        double offsetZ = waypoint.z() - view.worldZ;
        return offsetX * offsetX + offsetZ * offsetZ;
    }

    private static void drawXaeroWaypoint(@NotNull GuiGraphics graphics, @NotNull Font font, @NotNull MinimapFrameArt art, @NotNull MinimapView view, @NotNull XaeroWaypoint waypoint, boolean roundCorners, @NotNull Colors colors, float iconScale, float opacity) {
        String symbol = waypoint.symbol();
        // Glyphs are 7 pixels high and have one pixel of spacing on their right, which does not count for centering
        int glyphWidth = symbol.isEmpty() ? 0 : Math.max(0, font.width(symbol) - 1);
        // Like the direction badges, the box leaves one pixel of room around the glyphs inside its outline, and longer symbols make it wider
        int width = Math.max(XAERO_WAYPOINT_MIN_INNER_WIDTH, glyphWidth + 2) + 2;
        int height = XAERO_WAYPOINT_INNER_HEIGHT + 2;
        float offsetX = view.toScreenX(waypoint.x(), waypoint.z()) - view.centerX;
        float offsetY = view.toScreenY(waypoint.x(), waypoint.z()) - view.centerY;
        float[] clamped = art.clampToMapEdge(offsetX, offsetY, Math.max(width, height) * iconScale / 2.0F);
        int outline = colors.frameOutline();
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(snap(view.centerX + clamped[0] - width * iconScale / 2.0F), snap(view.centerY + clamped[1] - height * iconScale / 2.0F), 0.0F);
        pose.scale(iconScale, iconScale, 1.0F);
        if (roundCorners) {
            // Designs with round dots leave the corners of the outline out
            graphics.fill(1, 0, width - 1, 1, outline);
            graphics.fill(1, height - 1, width - 1, height, outline);
            graphics.fill(0, 1, 1, height - 1, outline);
            graphics.fill(width - 1, 1, width, height - 1, outline);
        } else {
            graphics.fill(0, 0, width, height, outline);
        }
        // Shaded like the other icons: a highlight in the top left corner and a darker right and bottom edge
        int shade = applyOpacity(multiplyRgb(waypoint.color(), XAERO_WAYPOINT_SHADE), opacity);
        graphics.fill(1, 1, width - 1, height - 1, applyOpacity(waypoint.color(), opacity));
        graphics.fill(width - 2, 2, width - 1, height - 1, shade);
        graphics.fill(1, height - 2, width - 2, height - 1, shade);
        graphics.fill(1, 1, 2, 2, applyOpacity(XAERO_WAYPOINT_HIGHLIGHT, opacity));
        if (glyphWidth > 0) {
            pose.translate(1 + Math.round((width - 2 - glyphWidth) / 2.0F), 2, 0.0F);
            graphics.drawString(font, symbol, 0, 0, applyOpacity(XaeroWaypoint.getSymbolColor(waypoint.color()), opacity), false);
        }
        pose.popPose();
    }

    private static int multiplyRgb(int argb, int factor) {
        int red = ((argb >> 16) & 0xFF) * factor / 0xFF;
        int green = ((argb >> 8) & 0xFF) * factor / 0xFF;
        int blue = (argb & 0xFF) * factor / 0xFF;
        return (argb & 0xFF000000) | (red << 16) | (green << 8) | blue;
    }

    private static void drawCardinalDirections(@NotNull GuiGraphics graphics, @NotNull MinimapElement element, @NotNull MinimapTextures.IconTexture icons, @NotNull MinimapFrameArt art, @NotNull MinimapView view, int x, int y, @NotNull Colors colors, float iconScale) {
        MinimapElement.CardinalDirections mode = element.getCardinalDirections();
        if (mode == MinimapElement.CardinalDirections.HIDDEN) return;
        Font font = Minecraft.getInstance().font;
        MinimapIconAtlas atlas = icons.atlas();
        int badgeWidth = atlas.getIconWidth(MinimapIconAtlas.Icon.BADGE);
        int badgeHeight = atlas.getIconHeight(MinimapIconAtlas.Icon.BADGE);
        for (int direction : DIRECTION_DRAW_ORDER) {
            boolean north = (direction == 0);
            if (!north && (mode == MinimapElement.CardinalDirections.NORTH_ONLY)) continue;
            float[] screenDirection = view.toScreenDirection(DIRECTION_VECTORS[direction][0], DIRECTION_VECTORS[direction][1]);
            float[] point = art.pointOnFrame(screenDirection[0], screenDirection[1]);
            float centerX = x + art.getMapCenterX() + point[0];
            float centerY = y + art.getMapCenterY() + point[1];
            float left = snap(centerX - badgeWidth * iconScale / 2.0F);
            float top = snap(centerY - badgeHeight * iconScale / 2.0F);
            var pose = graphics.pose();
            pose.pushPose();
            pose.translate(left, top, 0.0F);
            pose.scale(iconScale, iconScale, 1.0F);
            blitIconLayer(graphics, icons, MinimapIconAtlas.Icon.BADGE, MinimapIconAtlas.LAYER_INTERIOR, colors.badgeInterior());
            blitIconLayer(graphics, icons, MinimapIconAtlas.Icon.BADGE, MinimapIconAtlas.LAYER_FILL, north ? colors.frameDetail() : colors.frame());
            blitIconLayer(graphics, icons, MinimapIconAtlas.Icon.BADGE, MinimapIconAtlas.LAYER_SHADE, colors.white());
            blitIconLayer(graphics, icons, MinimapIconAtlas.Icon.BADGE, MinimapIconAtlas.LAYER_OUTLINE, colors.frameOutline());
            String letter = I18n.get("spiffyhud.elements.minimap.direction." + DIRECTION_KEYS[direction]);
            // Glyphs are 7 pixels high and have one pixel of spacing on their right, which does not count for centering
            pose.translate(Math.round((badgeWidth - (font.width(letter) - 1)) / 2.0F), Math.round((badgeHeight - 7) / 2.0F), 0.0F);
            graphics.drawString(font, letter, 0, 0, north ? colors.northText() : colors.directionText(), false);
            pose.popPose();
        }
    }

    private static void drawIcon(@NotNull GuiGraphics graphics, @NotNull MinimapTextures.IconTexture icons, @NotNull MinimapIconAtlas.Icon icon, @Nullable ResourceSupplier<ITexture> customTexture, float centerX, float centerY, float scale, float rotationDegrees, int color, @NotNull Colors colors) {
        MinimapIconAtlas atlas = icons.atlas();
        int width = atlas.getIconWidth(icon);
        int height = atlas.getIconHeight(icon);
        ITexture custom = resolveTexture(customTexture);
        var pose = graphics.pose();
        pose.pushPose();
        if (Math.abs(rotationDegrees) > 0.01F) {
            pose.translate(snap(centerX), snap(centerY), 0.0F);
            pose.mulPose(Vector3f.ZP.rotationDegrees(rotationDegrees));
            pose.scale(scale, scale, 1.0F);
            pose.translate(-width / 2.0F, -height / 2.0F, 0.0F);
        } else {
            pose.translate(snap(centerX - width * scale / 2.0F), snap(centerY - height * scale / 2.0F), 0.0F);
            pose.scale(scale, scale, 1.0F);
        }
        ResourceLocation customLocation = (custom != null) ? custom.getResourceLocation() : null;
        if (customLocation != null) {
            // Custom icons fill the square of the icon they replace and keep their own colors
            int size = Math.max(width, height);
            blit(graphics, customLocation, (width - size) / 2, (height - size) / 2, 0.0F, 0.0F, size, size, size, size, colors.white());
        } else {
            blitIconLayer(graphics, icons, icon, MinimapIconAtlas.LAYER_FILL, color);
            blitIconLayer(graphics, icons, icon, MinimapIconAtlas.LAYER_SHADE, colors.white());
            blitIconLayer(graphics, icons, icon, MinimapIconAtlas.LAYER_OUTLINE, colors.frameOutline());
        }
        pose.popPose();
    }

    private static void blitIconLayer(@NotNull GuiGraphics graphics, @NotNull MinimapTextures.IconTexture icons, @NotNull MinimapIconAtlas.Icon icon, int layer, int color) {
        if ((color >>> 24) == 0) return;
        MinimapIconAtlas atlas = icons.atlas();
        blit(graphics, icons.location(), 0, 0, MinimapIconAtlas.getU(layer), MinimapIconAtlas.getV(icon), atlas.getIconWidth(icon), atlas.getIconHeight(icon), MinimapIconAtlas.WIDTH, MinimapIconAtlas.HEIGHT, color);
    }

    private static void blitLayer(@NotNull GuiGraphics graphics, @NotNull MinimapTextures.FrameTexture frame, int layer, int x, int y, int color) {
        if ((color >>> 24) == 0) return;
        MinimapFrameArt art = frame.art();
        blit(graphics, frame.location(), x, y, 0.0F, (float) (layer * art.height), art.width, art.height, art.width, art.height * MinimapFrameArt.LAYER_COUNT, color);
    }

    private static void blit(@NotNull GuiGraphics graphics, @NotNull ResourceLocation location, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight, int color) {
        graphics.setColor(((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, (color >>> 24) / 255.0F);
        graphics.blit(location, x, y, u, v, width, height, textureWidth, textureHeight);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /**
     * Moves a GUI position to the closest real pixel of the screen, so pixel art icons that move over the map keep all their pixels the same size.
     */
    private static float snap(float guiPosition) {
        float scale = (float) Minecraft.getInstance().getWindow().getGuiScale();
        if (scale <= 0.0F) return guiPosition;
        return Math.round(guiPosition * scale) / scale;
    }

    @Nullable
    private static ITexture resolveTexture(@Nullable ResourceSupplier<ITexture> supplier) {
        if (supplier == null) return null;
        try {
            ITexture texture = supplier.get();
            if ((texture == null) || !texture.isReady() || (texture.getResourceLocation() == null)) return null;
            return texture;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static int applyOpacity(int argb, float opacity) {
        int alpha = Mth.clamp(Math.round((argb >>> 24) * opacity), 0, 255);
        return (alpha << 24) | (argb & 0x00FFFFFF);
    }

    private static int resolveColor(@NotNull Property.ColorProperty property, float opacity) {
        return applyOpacity(property.getDrawable().getColorInt(), opacity);
    }

    /**
     * The colors of the element for one frame, with its opacity applied.
     */
    private record Colors(int frame, int frameOutline, int frameDetail, int mapBackground, int badgeInterior, int mapTint, int playerArrow, int northText, int directionText, int hostileMobs, int passiveMobs, int players, int deathPoint, int white) {

        @NotNull
        static Colors of(@NotNull MinimapElement element, float opacity) {
            int mapBackground = resolveColor(element.mapBackgroundColor, opacity);
            // Badges always need a readable inside, even when the map background is fully transparent
            int badgeInterior = (mapBackground & 0x00FFFFFF) | (Math.max(mapBackground >>> 24, Math.round(0xB0 * opacity)) << 24);
            return new Colors(
                    resolveColor(element.frameColor, opacity),
                    resolveColor(element.frameOutlineColor, opacity),
                    resolveColor(element.frameDetailColor, opacity),
                    mapBackground,
                    badgeInterior,
                    resolveColor(element.mapTintColor, opacity),
                    resolveColor(element.playerArrowColor, opacity),
                    resolveColor(element.northColor, opacity),
                    resolveColor(element.directionsColor, opacity),
                    resolveColor(element.hostileMobsColor, opacity),
                    resolveColor(element.passiveMobsColor, opacity),
                    resolveColor(element.playersColor, opacity),
                    resolveColor(element.deathPointColor, opacity),
                    applyOpacity(0xFFFFFFFF, opacity)
            );
        }

    }

}
