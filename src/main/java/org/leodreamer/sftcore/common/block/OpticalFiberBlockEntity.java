package org.leodreamer.sftcore.common.block;

import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.common.optics.OpticalBeam;
import org.leodreamer.sftcore.common.optics.OpticalConduit;
import org.leodreamer.sftcore.common.optics.OpticalNetwork;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

public final class OpticalFiberBlockEntity extends BlockEntity implements OpticalConduit {

    public record Light(OpticalFlux flux, Direction direction) {

        private static final Codec<Light> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                OpticalFlux.CODEC.fieldOf("light").forGetter(Light::flux),
                Direction.CODEC.fieldOf("direction").forGetter(Light::direction)
            ).apply(instance, Light::new)
        );
    }

    public static Consumer<OpticalFiberBlockEntity> onVisibilityChanged = ignored -> {};
    private @Nullable OpticalBeam beam;
    private @Nullable Light visible;

    public OpticalFiberBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public Direction.Axis axis() {
        return getBlockState().getValue(OpticalFiberBlock.AXIS);
    }

    @Override
    public @Nullable OpticalBeam beam() {
        return beam;
    }

    public @Nullable Light visible() {
        return visible;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        OpticalNetwork.changed(level, worldPosition, axis());
    }

    @Override
    public void setRemoved() {
        OpticalNetwork.changed(level, worldPosition, axis());
        super.setRemoved();
        if (visible != null && level != null && level.isClientSide) {
            onVisibilityChanged.accept(this);
        }
    }

    @Override
    public void accept(@Nullable OpticalBeam beam) {
        this.beam = beam;
        syncLight(getBlockState());
    }

    // Paths are rebuilt on load. Only the two fields needed to render an open window travel to clients.
    void syncLight(BlockState state) {
        if (level == null || level.isClientSide) {
            return;
        }
        var next = beam != null && state.getValue(OpticalFiberBlock.WINDOWED) ?
            new Light(beam.light(), beam.direction()) : null;
        if (!Objects.equals(next, visible)) {
            visible = next;
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return visible == null ? new CompoundTag() :
            (CompoundTag) Light.CODEC.encodeStart(NbtOps.INSTANCE, visible).getOrThrow();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(
        Connection connection, ClientboundBlockEntityDataPacket packet,
        HolderLookup.Provider registries
    ) {
        handleUpdateTag(packet.getTag(), registries);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        visible = tag.isEmpty() ? null : Light.CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(null);
        onVisibilityChanged.accept(this);
    }
}
