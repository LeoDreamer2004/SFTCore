package org.leodreamer.sftcore.integration.jade.provider;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.error.PatternError;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class MultiblockErrorProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    public static final MultiblockErrorProvider INSTANCE = new MultiblockErrorProvider();

    @RegisterLanguage("Multiblock Structure Diagnostics")
    static final String JADE_CONFIG = "config.jade.plugin_sftcore.multiblock_error";

    private static final ResourceLocation ID = SFTCore.id("multiblock_error");
    private static final String MESSAGE = ID.toString();
    private static final String POSITION = MESSAGE + "_pos";

    private MultiblockErrorProvider() {}

    @Override
    public ResourceLocation getUid() {
        return ID;
    }

    @Override
    public int getDefaultPriority() {
        return 1;
    }

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof MultiblockControllerMachine machine) || machine.isFormed()) {
            return;
        }
        var issue = StructureIssue.find(machine);
        if (issue == null) {
            return;
        }
        tag.put(MESSAGE, accessor.encodeAsNbt(ComponentSerialization.STREAM_CODEC, issue.message()));
        var pos = issue.pos();
        if (!PatternError.CONTROLLER.equals(pos) && !machine.getBlockPos().equals(pos)) {
            tag.putLong(POSITION, pos.asLong());
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        var tag = accessor.getServerData();
        if (
            !tag.contains(MESSAGE) || !(accessor.getBlockEntity() instanceof MultiblockControllerMachine machine) ||
                machine.isFormed()
        ) {
            return;
        }
        accessor.decodeFromNbt(ComponentSerialization.STREAM_CODEC, tag.get(MESSAGE)).ifPresent(message -> {
            tooltip.add(message.copy().withStyle(ChatFormatting.GOLD));
            if (tag.contains(POSITION)) {
                StructureHighlight.show(BlockPos.of(tag.getLong(POSITION)));
            }
        });
    }
}
