package org.leodreamer.sftcore.common.dimension.platform;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.util.BitSet;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * One immutable, chunk-aligned repeat unit shared by world generation and the editor.
 * Palette indices are stored in X, Z, Y order, with index zero reserved for air.
 * All local heights are measured from the layer the player stands on.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PlatformTile {

    private static final Codec<PlatformTile> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            Codec.intRange(16, 256).fieldOf("size").forGetter(tile -> tile.size),
            Codec.INT.fieldOf("ground").forGetter(tile -> tile.ground),
            BlockState.CODEC.listOf(1, 256).fieldOf("palette").forGetter(tile -> tile.palette),
            Codec.BYTE_BUFFER.fieldOf("blocks").forGetter(tile -> ByteBuffer.wrap(tile.blocks)),
            Codec.BYTE_BUFFER.optionalFieldOf("cutaway", ByteBuffer.allocate(0))
                .forGetter(tile -> ByteBuffer.wrap(tile.cutaway.toByteArray()))
        ).apply(instance, PlatformTile::new)
    );

    private final int size;
    private final int ground;
    private final List<BlockState> palette;
    private final byte[] blocks;
    private final BitSet cutaway;

    private PlatformTile(
        int size,
        int ground,
        List<BlockState> palette,
        ByteBuffer blocks,
        ByteBuffer cutaway
    ) {
        this.size = size;
        this.ground = ground;
        this.palette = List.copyOf(palette);
        this.blocks = new byte[blocks.remaining()];
        blocks.get(this.blocks);
        this.cutaway = BitSet.valueOf(cutaway);
        if (
            size % 16 != 0 || this.blocks.length % (size * size) != 0 || ground < 0 || maxY() < 0 ||
                !palette.getFirst().isAir() || this.cutaway.length() > this.blocks.length
        ) {
            throw new IllegalArgumentException("Invalid platform dimensions or palette");
        }
        for (byte index : this.blocks) {
            if (Byte.toUnsignedInt(index) >= palette.size()) {
                throw new IllegalArgumentException("Unknown platform palette index");
            }
        }
    }

    static PlatformTile load(PlatformPreset preset) {
        String path = "/data/" + SFTCore.MOD_ID + "/platform/" + preset.getSerializedName() + ".nbt";
        try (var stream = PlatformTile.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Missing platform " + path);
            }
            var tag = NbtIo.readCompressed(stream, NbtAccounter.create(4L << 20));
            return CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read platform " + path, e);
        }
    }

    public int size() {
        return size;
    }

    public int minY() {
        return -ground;
    }

    public int maxY() {
        return blocks.length / (size * size) - ground - 1;
    }

    public boolean hasCutaway() {
        return !cutaway.isEmpty();
    }

    public List<BlockState> palette() {
        return palette;
    }

    public int indexAt(int x, int y, int z, boolean hideRoof) {
        int index = ((y + ground) * size + z) * size + x;
        return hideRoof && cutaway.get(index) ? 0 : Byte.toUnsignedInt(blocks[index]);
    }

    BlockState stateAt(int x, int y, int z) {
        return palette.get(indexAt(x, y, z, false));
    }
}
