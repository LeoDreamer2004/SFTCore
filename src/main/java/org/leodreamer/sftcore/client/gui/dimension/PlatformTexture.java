package org.leodreamer.sftcore.client.gui.dimension;

import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.dimension.platform.PlatformPreset;
import org.leodreamer.sftcore.common.dimension.platform.PlatformTile;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.blaze3d.platform.NativeImage;
import net.neoforged.neoforge.client.model.data.ModelData;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Packs horizontal slices eight across and appends four palette rows. See platform.fsh.
 * Air stores conservative height bounds for skipping empty space. Solid cells store surface lighting.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class PlatformTexture {

    private static final int SLICES = 8;
    private static final int PALETTE_ROWS = 4;

    private final PlatformTile tile;
    private final boolean cutaway;
    private final int size;
    private final int[] heights;
    private final int[] small;
    private final int[] large;
    private final byte[] light;

    private PlatformTexture(PlatformTile tile, boolean cutaway) {
        this.tile = tile;
        this.cutaway = cutaway;
        size = tile.size();
        heights = new int[size * size];
        small = new int[size * size / 16];
        large = new int[size * size / 64];
        light = new byte[size * size * (tile.maxY() - tile.minY() + 1)];
    }

    static DynamicTexture build(PlatformPreset preset, boolean cutaway) {
        var texture = new PlatformTexture(preset.tile(), cutaway);
        texture.prepare();
        return texture.upload();
    }

    private void prepare() {
        for (int y = tile.minY(); y <= tile.maxY(); y++) {
            int top = y - tile.minY() + 1;
            for (int z = 0; z < size; z++) {
                for (int x = 0; x < size; x++) {
                    int id = tile.indexAt(x, y, z, cutaway);
                    if (id != 0) {
                        heights[z * size + x] = top;
                        small[z / 4 * (size / 4) + x / 4] = top;
                        large[z / 8 * (size / 8) + x / 8] = top;
                        if (tile.palette().get(id).is(Blocks.OCHRE_FROGLIGHT)) {
                            illuminate(x, y, z);
                        }
                    }
                }
            }
        }
    }

    private void illuminate(int x, int y, int z) {
        for (int dy = Math.max(-6, tile.minY() - y); dy <= Math.min(6, tile.maxY() - y); dy++) {
            int layer = (y + dy - tile.minY()) * size;
            for (int dz = -6; dz <= 6; dz++) {
                int row = (layer + Math.floorMod(z + dz, size)) * size;
                for (int dx = -6; dx <= 6; dx++) {
                    int brightness = 255 - 6 * (dx * dx + dy * dy + dz * dz);
                    int i = row + Math.floorMod(x + dx, size);
                    if (brightness > Byte.toUnsignedInt(light[i])) {
                        light[i] = (byte) brightness;
                    }
                }
            }
        }
    }

    private DynamicTexture upload() {
        int layers = tile.maxY() - tile.minY() + 1;
        int rows = Math.ceilDiv(layers, SLICES) * size;
        var image = new NativeImage(Math.max(SLICES * size, tile.palette().size()), rows + PALETTE_ROWS, false);
        for (int y = 0; y < layers; y++) {
            for (int z = 0; z < size; z++) {
                for (int x = 0; x < size; x++) {
                    int id = tile.indexAt(x, y + tile.minY(), z, cutaway);
                    int pixel = id == 0 ? pack(
                        0, heights[z * size + x], small[z / 4 * (size / 4) + x / 4],
                        large[z / 8 * (size / 8) + x / 8]
                    ) :
                        pack(id, sunlight(x, y, z), Byte.toUnsignedInt(light[(y * size + z) * size + x]), 255);
                    image.setPixelRGBA(x + y % SLICES * size, z + y / SLICES * size, pixel);
                }
            }
        }
        // Air has no visible faces. Reuse its sprite slot for the single return portal at spawn.
        putMaterial(image, 0, rows, SFTBlocks.VOID_PORTAL.getDefaultState());
        for (int id = 1; id < tile.palette().size(); id++) {
            putMaterial(image, id, rows, tile.palette().get(id));
        }
        return new DynamicTexture(image);
    }

    private int sunlight(int x, int y, int z) {
        int shade = 0;
        for (int step = 1; step <= 8; step++) {
            int sx = Math.floorMod(x - step, size);
            int sz = Math.floorMod(z - step / 2, size);
            if (heights[sz * size + sx] > y + step + 1) {
                shade = 62;
                break;
            }
        }
        return 255 - shade;
    }

    @SuppressWarnings("resource") // Sprite contents belong to the block atlas.
    private static void putMaterial(NativeImage image, int id, int rows, BlockState state) {
        var top = sprite(state, Direction.UP);
        var side = sprite(state, Direction.NORTH);
        int tint = Minecraft.getInstance().getBlockColors().getColor(state, null, null, 0);
        if (state.is(Blocks.WATER)) {
            tint = 0x3F76E4;
        }
        image.setPixelRGBA(id, rows, pair(top.getX(), top.getY()));
        image.setPixelRGBA(id, rows + 1, pair(side.getX(), side.getY()));
        image.setPixelRGBA(id, rows + 2, pair(top.contents().width(), side.contents().width()));
        image.setPixelRGBA(id, rows + 3, pack(tint >> 16 & 255, tint >> 8 & 255, tint & 255, material(state)));
    }

    private static TextureAtlasSprite sprite(BlockState state, Direction face) {
        var minecraft = Minecraft.getInstance();
        if (state.is(Blocks.WATER)) {
            return minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(ResourceLocation.withDefaultNamespace("block/water_still"));
        }
        var model = minecraft.getBlockRenderer().getBlockModel(state);
        var quads = model.getQuads(state, face, RandomSource.create(0), ModelData.EMPTY, null);
        return quads.isEmpty() ? model.getParticleIcon(ModelData.EMPTY) : quads.getFirst().getSprite();
    }

    private static int material(BlockState state) {
        if (state.is(Blocks.WATER)) {
            return 1;
        }
        if (state.is(Blocks.GLASS)) {
            return 2;
        }
        if (state.is(Blocks.LIGHT_BLUE_STAINED_GLASS)) {
            return 3;
        }
        if (state.is(Blocks.OCHRE_FROGLIGHT)) {
            return 4;
        }
        if (state.getBlock() instanceof FenceBlock) {
            if (state.getValue(FenceBlock.EAST)) {
                return 5;
            }
            return state.getValue(FenceBlock.NORTH) ? 6 : 7;
        }
        if (state.getBlock() instanceof SlabBlock) {
            return 8;
        }
        if (state.is(BlockTags.LEAVES)) {
            return 9;
        }
        return 0;
    }

    private static int pair(int a, int b) {
        return a | b << 16;
    }

    private static int pack(int r, int g, int b, int a) {
        return r | g << 8 | b << 16 | a << 24;
    }
}
