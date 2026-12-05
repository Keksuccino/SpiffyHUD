package de.keksuccino.spiffyhud.customization.elements.minimap;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The GPU texture of the terrain of the minimap. This class holds everything that talks to the texture API of the game,
 * which is different in every Minecraft version, so the rest of the minimap stays the same everywhere.<br><br>
 *
 * The texture repeats itself (its sampler wraps around) and only gets updated in tiles of one chunk, see {@link MinimapTerrainCache}.
 */
final class MinimapTerrainTexture {

    private static final Identifier LOCATION = Identifier.fromNamespaceAndPath("spiffyhud", "minimap/terrain");

    private final int size;
    private final int tileSize;
    @NotNull
    private final DynamicTexture texture;
    @NotNull
    private final NativeImage tile;
    @Nullable
    private CommandEncoder encoder;

    MinimapTerrainTexture(int size, int tileSize) {
        this.size = size;
        this.tileSize = tileSize;
        // Repeating sampler with nearest filtering, so blocks stay sharp and the texture wraps around
        this.texture = new DynamicTexture(() -> "SpiffyHUD minimap terrain", size, size, true);
        this.texture.upload();
        Minecraft.getInstance().getTextureManager().register(LOCATION, this.texture);
        this.tile = new NativeImage(tileSize, tileSize, false);
    }

    /**
     * Writes one tile of the given ARGB pixels to the texture.
     *
     * @param pixels All pixels of the terrain, row by row, with a row length of the size of the texture.
     * @param x The X position of the tile in the texture.
     * @param y The Y position of the tile in the texture.
     */
    void uploadTile(int @NotNull [] pixels, int x, int y) {
        for (int ty = 0; ty < this.tileSize; ty++) {
            int row = (y + ty) * this.size + x;
            for (int tx = 0; tx < this.tileSize; tx++) {
                this.tile.setPixel(tx, ty, pixels[row + tx]);
            }
        }
        // The encoder copies the pixels right away, so the same tile image can get filled again for the next tile
        if (this.encoder == null) this.startUploads();
        this.encoder.writeToTexture(this.texture.getTexture(), this.tile, 0, 0, x, y, this.tileSize, this.tileSize, 0, 0);
    }

    /**
     * Has to get called before a batch of {@link #uploadTile(int[], int, int)} calls.
     */
    void startUploads() {
        this.encoder = RenderSystem.getDevice().createCommandEncoder();
    }

    /**
     * Makes the whole texture transparent.
     */
    void clear() {
        this.texture.getPixels().fillRect(0, 0, this.size, this.size, 0);
        this.texture.upload();
    }

    @NotNull
    GpuTextureView getTextureView() {
        return this.texture.getTextureView();
    }

    @NotNull
    GpuSampler getSampler() {
        return this.texture.getSampler();
    }

}
