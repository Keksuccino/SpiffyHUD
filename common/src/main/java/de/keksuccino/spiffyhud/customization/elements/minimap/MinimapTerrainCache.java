package de.keksuccino.spiffyhud.customization.elements.minimap;

import de.keksuccino.fancymenu.events.ticking.ClientTickEvent;
import de.keksuccino.fancymenu.util.event.acara.EventListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MaterialColor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.Arrays;

/**
 * Keeps the colors of the terrain around the player, for all minimaps at once.<br><br>
 *
 * The colors live in a square of {@link #SIZE} blocks that repeats itself (see {@link MinimapView#toTextureCoordinate(double, int)}): block {@code (x, z)} always has the pixel
 * {@code (x mod SIZE, z mod SIZE)}. When the player walks, only the chunks that come into view need new colors, and the map can
 * draw the texture with world coordinates as texture coordinates. Every chunk has its own tile of 16x16 pixels.<br><br>
 *
 * The cache only works while a minimap asks for terrain (see {@link #request(float)}). It scans a few chunks per client tick,
 * nearest first, and scans chunks again from time to time to catch changed blocks. Tiles get uploaded to the GPU right before a minimap gets drawn.
 */
public final class MinimapTerrainCache {

    private static final Logger LOGGER = LogManager.getLogger();

    public static final MinimapTerrainCache INSTANCE = new MinimapTerrainCache();

    /** The size of the terrain square in blocks. The map must never show blocks that are farther away than half of it. */
    public static final int SIZE = 512;
    /** The farthest distance in blocks a map may show, which leaves one chunk of room to the edge of the terrain square. */
    public static final float MAX_VIEW_RADIUS = SIZE / 2.0F - 16.0F;
    private static final int TILE = 16;
    private static final int SLOTS_PER_SIDE = SIZE / TILE;
    private static final int MAX_RADIUS_CHUNKS = SLOTS_PER_SIDE / 2 - 1;
    private static final long EMPTY_SLOT = Long.MIN_VALUE;
    private static final long NEVER = Long.MIN_VALUE / 2;
    /** Minimaps that got drawn within this many ticks keep the cache working. */
    private static final int ACTIVE_TICKS = 40;
    private static final int MAX_SCANS_PER_TICK = 24;
    private static final long MAX_SCAN_NANOS_PER_TICK = 2_000_000L;
    private static final int MAX_UPLOADS_PER_FRAME = 128;
    private static final int MAX_WATER_DEPTH = 24;
    private static final int MAX_CAVE_SCAN_DEPTH = 48;
    /** The order to visit chunks in: all offsets around the player, nearest first. */
    private static final int[][] OFFSETS_BY_DISTANCE = buildOffsetsByDistance(MAX_RADIUS_CHUNKS);

    private final int[] pixels = new int[SIZE * SIZE];
    private final long[] slotChunk = new long[SLOTS_PER_SIDE * SLOTS_PER_SIDE];
    private final long[] slotScanTick = new long[SLOTS_PER_SIDE * SLOTS_PER_SIDE];
    private final boolean[] slotLoaded = new boolean[SLOTS_PER_SIDE * SLOTS_PER_SIDE];
    private final boolean[] slotDirty = new boolean[SLOTS_PER_SIDE * SLOTS_PER_SIDE];
    private int dirtyCount = 0;
    private boolean clearTexture = false;
    @Nullable
    private MinimapTerrainTexture texture;
    /** The level the terrain belongs to, or {@link #DEMO_SOURCE} for the demo terrain. */
    @Nullable
    private Object source;
    private static final Object DEMO_SOURCE = new Object();
    private long tick = 0;
    private long lastRequestTick = Long.MIN_VALUE / 4;
    private float requestedRadius = 0.0F;
    private int caveScanY = Integer.MIN_VALUE;
    private final BlockPos.MutableBlockPos scanPos = new BlockPos.MutableBlockPos();
    private final BlockPos.MutableBlockPos depthPos = new BlockPos.MutableBlockPos();
    private final int[] columnHeights = new int[TILE * TILE];
    private final int[] columnColors = new int[TILE * TILE];
    private final boolean[] columnRelief = new boolean[TILE * TILE];
    private final int[] northHeights = new int[TILE];
    private final int[] westHeights = new int[TILE];

    private MinimapTerrainCache() {
        Arrays.fill(this.slotChunk, EMPTY_SLOT);
        Arrays.fill(this.slotScanTick, NEVER);
    }

    /**
     * Tells the cache that a minimap gets drawn and how far it reaches. Has to get called every time a minimap gets drawn.
     *
     * @param radiusBlocks The largest distance in blocks between the player and a block on the map.
     */
    public void request(float radiusBlocks) {
        if (this.lastRequestTick != this.tick) {
            this.lastRequestTick = this.tick;
            this.requestedRadius = 0.0F;
        }
        this.requestedRadius = Math.max(this.requestedRadius, Math.min(radiusBlocks, MAX_VIEW_RADIUS));
    }

    @EventListener
    public void onClientTickPost(ClientTickEvent.Post e) {
        this.tick++;
        if ((this.tick - this.lastRequestTick) > ACTIVE_TICKS) return;
        try {
            this.update();
        } catch (Exception ex) {
            LOGGER.error("[SPIFFYHUD] Failed to update the terrain of the minimap!", ex);
        }
    }

    private void update() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        Player player = minecraft.player;
        Object newSource = ((level != null) && (player != null)) ? level : DEMO_SOURCE;
        if (newSource != this.source) {
            this.reset();
            this.source = newSource;
        }
        int centerX = 0;
        int centerZ = 0;
        boolean cave = false;
        if (newSource != DEMO_SOURCE) {
            centerX = player.getBlockX();
            centerZ = player.getBlockZ();
            cave = level.dimensionType().hasCeiling();
            if (cave) {
                int scanY = player.getBlockY() + 1;
                // Cave maps show the floor below the player, so they get scanned again when the player moves up or down
                if (Math.abs(scanY - this.caveScanY) >= 3) {
                    this.caveScanY = scanY;
                    Arrays.fill(this.slotScanTick, NEVER);
                }
            }
        }
        int playerChunkX = centerX >> 4;
        int playerChunkZ = centerZ >> 4;
        int radiusChunks = Math.max(2, Math.min(MAX_RADIUS_CHUNKS, (int) Math.ceil(this.requestedRadius / TILE) + 1));
        int scans = 0;
        long deadline = System.nanoTime() + MAX_SCAN_NANOS_PER_TICK;
        for (int[] offset : OFFSETS_BY_DISTANCE) {
            int ring = Math.max(Math.abs(offset[0]), Math.abs(offset[1]));
            if (ring > radiusChunks) break;
            int chunkX = playerChunkX + offset[0];
            int chunkZ = playerChunkZ + offset[1];
            int slot = slotIndex(chunkX, chunkZ);
            long key = chunkKey(chunkX, chunkZ);
            if (this.slotChunk[slot] != key) {
                // The slot still shows a chunk that is far away now, so it gets cleared before anybody can see it at the wrong place
                this.slotChunk[slot] = key;
                this.slotScanTick[slot] = NEVER;
                this.fillSlot(slot, 0);
            }
            boolean needsScan = (this.slotScanTick[slot] == NEVER) || ((this.tick - this.slotScanTick[slot]) >= this.getRescanInterval(ring, this.slotLoaded[slot]));
            if (needsScan && (scans < MAX_SCANS_PER_TICK) && (System.nanoTime() < deadline)) {
                scans++;
                this.slotScanTick[slot] = this.tick;
                if (newSource == DEMO_SOURCE) {
                    this.scanDemoChunk(slot, chunkX, chunkZ);
                } else {
                    this.scanChunk(level, slot, chunkX, chunkZ, cave);
                }
            }
        }
    }

    private int getRescanInterval(int ring, boolean loaded) {
        if (!loaded) return 20;
        if (ring <= 1) return 20;
        if (ring <= 3) return 60;
        return 200;
    }

    private void scanDemoChunk(int slot, int chunkX, int chunkZ) {
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        for (int z = 0; z < TILE; z++) {
            for (int x = 0; x < TILE; x++) {
                this.columnColors[z * TILE + x] = MinimapTerrainColors.demoColor(baseX + x, baseZ + z);
            }
        }
        this.slotLoaded[slot] = true;
        this.writeSlot(slot, this.columnColors);
    }

    private void scanChunk(@NotNull ClientLevel level, int slot, int chunkX, int chunkZ, boolean cave) {
        LevelChunk chunk = level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
        if (chunk == null) {
            this.slotLoaded[slot] = false;
            this.fillSlot(slot, 0);
            return;
        }
        this.slotLoaded[slot] = true;
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        int minY = level.getMinBuildHeight();
        for (int z = 0; z < TILE; z++) {
            for (int x = 0; x < TILE; x++) {
                int i = z * TILE + x;
                if (cave) {
                    this.scanCaveColumn(level, chunk, baseX + x, baseZ + z, minY, i);
                } else {
                    this.scanSurfaceColumn(level, chunk, baseX + x, baseZ + z, minY, i);
                }
            }
        }
        this.collectNeighborHeights(level, chunkX, chunkZ, cave);
        for (int z = 0; z < TILE; z++) {
            for (int x = 0; x < TILE; x++) {
                int i = z * TILE + x;
                int color = this.columnColors[i];
                if (!this.columnRelief[i] || (color == 0)) continue;
                int height = this.columnHeights[i];
                int northHeight = (z > 0) ? this.columnHeights[i - TILE] : this.northHeights[x];
                int westHeight = (x > 0) ? this.columnHeights[i - 1] : this.westHeights[z];
                float factor = MinimapTerrainColors.reliefFactor(height, northHeight, westHeight) * MinimapTerrainColors.grain(baseX + x, baseZ + z);
                this.columnColors[i] = MinimapTerrainColors.shade(color, factor);
            }
        }
        this.writeSlot(slot, this.columnColors);
    }

    private void scanSurfaceColumn(@NotNull ClientLevel level, @NotNull LevelChunk chunk, int blockX, int blockZ, int minY, int index) {
        BlockPos.MutableBlockPos pos = this.scanPos;
        int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockX, blockZ);
        BlockState state;
        MaterialColor mapColor;
        do {
            pos.set(blockX, y, blockZ);
            state = chunk.getBlockState(pos);
            mapColor = state.getMapColor(level, pos);
            y--;
        } while ((mapColor == MaterialColor.NONE) && (y >= minY));
        y++;
        if (mapColor == MaterialColor.NONE) {
            this.setColumn(index, 0, y, false);
            return;
        }
        if (!state.getFluidState().isEmpty() && state.getFluidState().is(FluidTags.WATER)) {
            int depth = 0;
            BlockPos.MutableBlockPos below = this.depthPos.set(blockX, y - 1, blockZ);
            while ((depth < MAX_WATER_DEPTH) && (below.getY() >= minY) && !chunk.getBlockState(below).getFluidState().isEmpty()) {
                depth++;
                below.move(0, -1, 0);
            }
            int water = BiomeColors.getAverageWaterColor(level, pos);
            float factor = MinimapTerrainColors.WATER_FACTOR * MinimapTerrainColors.waterDepthFactor(depth) * ((((blockX + blockZ) & 1) == 0) ? 1.0F : 0.97F);
            this.setColumn(index, MinimapTerrainColors.shade(water, factor), y, false);
            return;
        }
        this.setColumn(index, this.getBlockColor(level, pos, mapColor), y, true);
    }

    /**
     * Cave maps (for dimensions with a ceiling, like the Nether) show the first floor below the player, and walls where the player could not walk.
     */
    private void scanCaveColumn(@NotNull ClientLevel level, @NotNull LevelChunk chunk, int blockX, int blockZ, int minY, int index) {
        BlockPos.MutableBlockPos pos = this.scanPos;
        int startY = this.caveScanY;
        pos.set(blockX, startY, blockZ);
        BlockState state = chunk.getBlockState(pos);
        MaterialColor mapColor = state.getMapColor(level, pos);
        if (!state.isAir() && (mapColor != MaterialColor.NONE)) {
            this.setColumn(index, MinimapTerrainColors.shade(mapColor.col, MinimapTerrainColors.WALL_FACTOR), startY + 1, true);
            return;
        }
        for (int y = startY - 1; (y >= minY) && (y >= startY - MAX_CAVE_SCAN_DEPTH); y--) {
            pos.set(blockX, y, blockZ);
            state = chunk.getBlockState(pos);
            if (state.isAir()) continue;
            mapColor = state.getMapColor(level, pos);
            if (mapColor == MaterialColor.NONE) continue;
            float depthFactor = Math.max(0.55F, 1.0F - (startY - y) * 0.025F);
            int color = this.getBlockColor(level, pos, mapColor);
            this.setColumn(index, MinimapTerrainColors.shade(color, depthFactor), y, true);
            return;
        }
        this.setColumn(index, 0, minY, false);
    }

    private int getBlockColor(@NotNull ClientLevel level, @NotNull BlockPos pos, @NotNull MaterialColor mapColor) {
        if (mapColor == MaterialColor.GRASS) {
            return MinimapTerrainColors.shade(BiomeColors.getAverageGrassColor(level, pos), MinimapTerrainColors.GRASS_FACTOR);
        }
        if (mapColor == MaterialColor.PLANT) {
            return MinimapTerrainColors.shade(BiomeColors.getAverageFoliageColor(level, pos), MinimapTerrainColors.FOLIAGE_FACTOR);
        }
        return 0xFF000000 | mapColor.col;
    }

    private void setColumn(int index, int color, int height, boolean relief) {
        this.columnColors[index] = color;
        this.columnHeights[index] = height;
        this.columnRelief[index] = relief;
    }

    /**
     * Collects the heights of the row north and the column west of the chunk, so the relief has no seams at chunk borders.
     * Neighbors that are not loaded count as flat.
     */
    private void collectNeighborHeights(@NotNull ClientLevel level, int chunkX, int chunkZ, boolean cave) {
        LevelChunk north = cave ? null : level.getChunkSource().getChunk(chunkX, chunkZ - 1, ChunkStatus.FULL, false);
        LevelChunk west = cave ? null : level.getChunkSource().getChunk(chunkX - 1, chunkZ, ChunkStatus.FULL, false);
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        for (int k = 0; k < TILE; k++) {
            this.northHeights[k] = (north != null) ? north.getHeight(Heightmap.Types.WORLD_SURFACE, baseX + k, baseZ - 1) : this.columnHeights[k];
            this.westHeights[k] = (west != null) ? west.getHeight(Heightmap.Types.WORLD_SURFACE, baseX - 1, baseZ + k) : this.columnHeights[k * TILE];
        }
    }

    private void writeSlot(int slot, int @NotNull [] colors) {
        int originX = (slot % SLOTS_PER_SIDE) * TILE;
        int originZ = (slot / SLOTS_PER_SIDE) * TILE;
        for (int z = 0; z < TILE; z++) {
            System.arraycopy(colors, z * TILE, this.pixels, (originZ + z) * SIZE + originX, TILE);
        }
        this.markDirty(slot);
    }

    private void fillSlot(int slot, int color) {
        int originX = (slot % SLOTS_PER_SIDE) * TILE;
        int originZ = (slot / SLOTS_PER_SIDE) * TILE;
        for (int z = 0; z < TILE; z++) {
            int start = (originZ + z) * SIZE + originX;
            Arrays.fill(this.pixels, start, start + TILE, color);
        }
        this.markDirty(slot);
    }

    private void markDirty(int slot) {
        if (!this.slotDirty[slot]) {
            this.slotDirty[slot] = true;
            this.dirtyCount++;
        }
    }

    private void reset() {
        Arrays.fill(this.pixels, 0);
        Arrays.fill(this.slotChunk, EMPTY_SLOT);
        Arrays.fill(this.slotScanTick, NEVER);
        Arrays.fill(this.slotLoaded, false);
        Arrays.fill(this.slotDirty, false);
        this.dirtyCount = 0;
        this.caveScanY = Integer.MIN_VALUE;
        this.clearTexture = true;
    }

    /**
     * Brings the GPU texture up to date. Has to get called on the render thread before the terrain gets drawn.
     * Uploads only tiles that changed, and at most {@link #MAX_UPLOADS_PER_FRAME} of them per call.
     */
    public void prepareTexture() {
        if (this.texture == null) {
            this.texture = new MinimapTerrainTexture(SIZE, TILE);
            this.clearTexture = false;
        }
        if (this.clearTexture) {
            this.clearTexture = false;
            this.texture.clear();
        }
        if (this.dirtyCount <= 0) return;
        this.texture.startUploads();
        int uploads = 0;
        for (int slot = 0; (slot < this.slotDirty.length) && (uploads < MAX_UPLOADS_PER_FRAME); slot++) {
            if (!this.slotDirty[slot]) continue;
            this.slotDirty[slot] = false;
            this.dirtyCount--;
            uploads++;
            this.texture.uploadTile(this.pixels, (slot % SLOTS_PER_SIDE) * TILE, (slot / SLOTS_PER_SIDE) * TILE);
        }
    }

    /**
     * Returns the GPU texture of the terrain, or {@code null} before {@link #prepareTexture()} created it.
     */
    @Nullable
    MinimapTerrainTexture getTexture() {
        return this.texture;
    }

    private static int slotIndex(int chunkX, int chunkZ) {
        return Math.floorMod(chunkZ, SLOTS_PER_SIDE) * SLOTS_PER_SIDE + Math.floorMod(chunkX, SLOTS_PER_SIDE);
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX & 0xFFFFFFFFL) | (((long) chunkZ & 0xFFFFFFFFL) << 32);
    }

    private static int[][] buildOffsetsByDistance(int radius) {
        int side = radius * 2 + 1;
        int[][] offsets = new int[side * side][];
        int index = 0;
        for (int dz = -radius; dz <= radius; dz++) {
            for (int dx = -radius; dx <= radius; dx++) {
                offsets[index++] = new int[]{dx, dz};
            }
        }
        // Sorted by ring first (so the loop can stop at the requested radius), then by real distance
        Arrays.sort(offsets, (a, b) -> {
            int ringA = Math.max(Math.abs(a[0]), Math.abs(a[1]));
            int ringB = Math.max(Math.abs(b[0]), Math.abs(b[1]));
            if (ringA != ringB) return Integer.compare(ringA, ringB);
            return Integer.compare(a[0] * a[0] + a[1] * a[1], b[0] * b[0] + b[1] * b[1]);
        });
        return offsets;
    }

}
