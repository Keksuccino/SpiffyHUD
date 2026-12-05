package de.keksuccino.spiffyhud.customization.elements.minimap;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

/**
 * The GPU texture of the terrain of the minimap. This class holds everything that talks to the texture API of the game,
 * which is different in every Minecraft version, so the rest of the minimap stays the same everywhere.<br><br>
 *
 * The texture repeats itself and only gets updated in tiles of one chunk, see {@link MinimapTerrainCache}.
 * {@link DynamicTexture} never clamps its texture, so it keeps the repeating wrap mode OpenGL gives new textures,
 * and its uploads use nearest filtering, so blocks stay sharp.
 */
final class MinimapTerrainTexture {

    private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath("spiffyhud", "minimap/terrain");

    private final int size;
    private final int tileSize;
    @NotNull
    private final DynamicTexture texture;
    @NotNull
    private final NativeImage tile;

    MinimapTerrainTexture(int size, int tileSize) {
        this.size = size;
        this.tileSize = tileSize;
        this.texture = new DynamicTexture(size, size, true);
        this.texture.upload();
        Minecraft.getInstance().getTextureManager().register(LOCATION, this.texture);
        this.tile = new NativeImage(tileSize, tileSize, false);
    }

    /**
     * Writes one tile of the given ARGB pixels to the texture. {@link #startUploads()} has to run before a batch of uploads.
     *
     * @param pixels All pixels of the terrain, row by row, with a row length of the size of the texture.
     * @param x The X position of the tile in the texture.
     * @param y The Y position of the tile in the texture.
     */
    void uploadTile(int @NotNull [] pixels, int x, int y) {
        for (int ty = 0; ty < this.tileSize; ty++) {
            int row = (y + ty) * this.size + x;
            for (int tx = 0; tx < this.tileSize; tx++) {
                this.tile.setPixelRGBA(tx, ty, toAbgr(pixels[row + tx]));
            }
        }
        // Uploads right away into the bound texture, so the same tile image can get filled again for the next tile
        this.tile.upload(0, x, y, 0, 0, this.tileSize, this.tileSize, false, false);
    }

    /**
     * Binds the texture, so the following {@link #uploadTile(int[], int, int)} calls write into it.
     */
    void startUploads() {
        this.texture.bind();
    }

    /**
     * Makes the whole texture transparent.
     */
    void clear() {
        NativeImage pixels = this.texture.getPixels();
        if (pixels != null) pixels.fillRect(0, 0, this.size, this.size, 0);
        this.texture.upload();
    }

    int getId() {
        return this.texture.getId();
    }

    /**
     * Native images store their pixels as ABGR.
     */
    static int toAbgr(int argb) {
        return (argb & 0xFF00FF00) | ((argb >> 16) & 0xFF) | ((argb & 0xFF) << 16);
    }

}
