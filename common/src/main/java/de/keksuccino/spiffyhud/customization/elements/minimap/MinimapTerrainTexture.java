package de.keksuccino.spiffyhud.customization.elements.minimap;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector4f;
import org.joml.Vector4fc;

/**
 * The GPU texture of the terrain of the minimap. This class holds everything that talks to the texture API of the game,
 * which is different in every Minecraft version, so the rest of the minimap stays the same everywhere.<br><br>
 *
 * The texture repeats itself (its sampler wraps around) and only gets updated in tiles of one chunk, see {@link MinimapTerrainCache}.
 * It has no copy of its pixels on the CPU side: tiles get written straight to the GPU texture, and clearing it happens on the GPU too,
 * which is why the texture is also a render attachment.
 */
final class MinimapTerrainTexture {

    private static final Identifier LOCATION = Identifier.fromNamespaceAndPath("spiffyhud", "minimap/terrain");
    private static final Vector4fc TRANSPARENT = new Vector4f(0.0F, 0.0F, 0.0F, 0.0F);

    private final int size;
    private final int tileSize;
    @NotNull
    private final TextureResources texture;
    @NotNull
    private final NativeImage tile;
    @Nullable
    private CommandEncoder encoder;

    MinimapTerrainTexture(int size, int tileSize) {
        this.size = size;
        this.tileSize = tileSize;
        GpuDevice device = RenderSystem.getDevice();
        int usage = GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_COPY_SRC | GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_RENDER_ATTACHMENT;
        GpuTexture gpuTexture = device.createTexture(() -> "SpiffyHUD minimap terrain", usage, GpuFormat.RGBA8_UNORM, size, size, 1, 1);
        // Repeating sampler with nearest filtering, so blocks stay sharp and the texture wraps around
        this.texture = new TextureResources(gpuTexture, device.createTextureView(gpuTexture), RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST));
        // The texture lives as long as the game, so nothing ever releases it from the texture manager
        Minecraft.getInstance().getTextureManager().registerProvider(LOCATION, new ExternalTextureProvider(this.texture));
        this.tile = new NativeImage(tileSize, tileSize, false);
        this.clear();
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
        this.tile.writeToGpuTexture(this.encoder, this.texture.texture(), 0, 0, x, y);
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
        RenderSystem.getDevice().createCommandEncoder().clearColorTexture(this.texture.texture(), TRANSPARENT);
    }

    @NotNull
    GpuTextureView getTextureView() {
        return this.texture.textureView();
    }

    @NotNull
    GpuSampler getSampler() {
        return this.texture.sampler();
    }

}
