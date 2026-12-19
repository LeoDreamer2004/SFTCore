package org.leodreamer.sftcore.integration.mek;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTBlockEntities;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.entity.BlockEntityTicker;

import mekanism.common.MekanismLang;
import mekanism.common.block.attribute.AttributeTier;
import mekanism.common.block.transmitter.BlockLargeTransmitter;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.item.block.transmitter.ItemBlockMechanicalPipe;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.common.tier.PipeTier;
import mekanism.common.tile.base.CapabilityTileEntity;
import mekanism.common.tile.transmitter.TileEntityMechanicalPipe;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import mekanism.common.util.text.TextUtils;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.List;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PrismaticPipe extends BlockLargeTransmitter<TileEntityMechanicalPipe> {

    @RegisterLanguage("Prismatic Mechanical Pipe")
    private static final String NAME = "block.sftcore.prismatic_mechanical_pipe";

    @Accent(TEAL)
    @RegisterLanguage("Transfer capacity: %s mB/t")
    private static final String CAPACITY = "block.sftcore.prismatic_mechanical_pipe.tooltip.capacity";

    @Accent(SKY)
    @RegisterLanguage("Pump rate: %s mB/t")
    private static final String PUMP_RATE = "block.sftcore.prismatic_mechanical_pipe.tooltip.pump_rate";

    public static final int RATE = 64_000_000;

    public PrismaticPipe() {
        super(createType());
    }

    @Override
    public MutableComponent getName() {
        return super.getName().withColor(0xFFD36A);
    }

    private static BlockTypeTile<TileEntityMechanicalPipe> createType() {
        // Mekanism reads the ticker from its holder. Resolve the type registered by Registrate under the same key.
        var holder = new TileEntityTypeRegistryObject<TileEntityMechanicalPipe>(
            SFTBlockEntities.PRISMATIC_MECHANICAL_PIPE.getKey()
        ) {

            @Override
            @Nullable
            public BlockEntityTicker<TileEntityMechanicalPipe> getTicker(boolean isClient) {
                return isClient ? null : TileEntityTransmitter::tickServer;
            }
        };
        return BlockTypeTile.BlockTileBuilder.<TileEntityMechanicalPipe>createBlock(
            () -> holder, MekanismLang.DESCRIPTION_PIPE
        ).with(new AttributeTier<>(PipeTier.ULTIMATE)).build();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        var type = SFTBlockEntities.PRISMATIC_MECHANICAL_PIPE.get();
        event.registerBlockEntity(Capabilities.ALLOY_INTERACTION, type, (pipe, side) -> pipe);
        event.registerBlockEntity(Capabilities.CONFIGURABLE, type, TileEntityTransmitter.CONFIGURABLE_PROVIDER);
        event.registerBlockEntity(Capabilities.FLUID.block(), type, CapabilityTileEntity.FLUID_HANDLER_PROVIDER);
    }

    public static final class PipeItem extends ItemBlockMechanicalPipe {

        public PipeItem(PrismaticPipe block, Properties properties) {
            super(block, properties);
        }

        @Override
        public Component getName(ItemStack stack) {
            return getBlock().getName();
        }

        @Override
        protected void addStats(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            String rate = TextUtils.format(RATE);
            tooltip.add(Component.translatable(CAPACITY, rate));
            tooltip.add(Component.translatable(PUMP_RATE, rate));
        }
    }
}
