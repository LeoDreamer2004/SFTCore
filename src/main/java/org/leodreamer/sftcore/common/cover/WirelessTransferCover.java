package org.leodreamer.sftcore.common.cover;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTDataComponents;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.WorkableTieredMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.machine.electric.PumpMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.common.machine.storage.CrateMachine;
import com.gregtechceu.gtceu.common.machine.storage.DrumMachine;
import com.gregtechceu.gtceu.common.machine.storage.QuantumChestMachine;
import com.gregtechceu.gtceu.common.machine.storage.QuantumTankMachine;
import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;
import com.gregtechceu.gtceu.utils.GTTransferUtils;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WirelessTransferCover extends CoverBehavior {

    public static final int TRANSFER_ITEM = 1;
    public static final int TRANSFER_FLUID = 2;

    @Accent(SAND)
    @RegisterLanguage("Sneak-right-click a container: Bind the selected face")
    private static final String BIND = "item.sftcore.wireless_transfer.tooltip.2";

    @Accent(ROSE)
    @RegisterLanguage("Sneak-right-click in the air: Clear the link")
    private static final String UNBIND = "item.sftcore.wireless_transfer.tooltip.unbind";

    @RegisterLanguage("Wirelessly sends items from the machine to a linked container")
    private static final String ITEM_TOOLTIP = "item.sftcore.wireless_transfer.item.tooltip.1";

    @RegisterLanguage("Wirelessly sends fluids from the machine to a linked tank")
    private static final String FLUID_TOOLTIP = "item.sftcore.wireless_transfer.fluid.tooltip.1";

    public static SFTTooltipsBuilder getTooltips(int transferType) {
        return SFTTooltipsBuilder.of()
            .description(transferType == TRANSFER_ITEM ? ITEM_TOOLTIP : FLUID_TOOLTIP)
            .component(BIND)
            .component(UNBIND);
    }

    protected final int transferType;

    private TickableSubscription subscription;
    private ServerLevel targetLevel;

    @SaveField
    private String dimensionId;

    @SaveField
    private BlockPos targetPos;

    @SaveField
    private Direction facing;

    public WirelessTransferCover(
        CoverDefinition definition,
        ICoverable coverHolder,
        Direction attachedSide,
        int transferType
    ) {
        super(definition, coverHolder, attachedSide);
        this.transferType = transferType;
    }

    @Override
    public boolean canAttach() {
        var machine = MetaMachine.getMachine(coverHolder.getLevel(), coverHolder.getBlockPos());
        if (!super.canAttach() || machine == null || !supportsMachine(machine)) {
            return false;
        }
        if (allowsMultiple()) {
            return true;
        }
        for (var cover : machine.getCoverContainer().getCovers()) {
            if (cover.coverDefinition == coverDefinition) {
                return false;
            }
        }
        return true;
    }

    protected boolean allowsMultiple() {
        return false;
    }

    protected boolean supportsMachine(MetaMachine machine) {
        if (machine instanceof WorkableTieredMachine workable) {
            return transferType == TRANSFER_ITEM ? workable.exportItems.getSlots() > 0 :
                workable.exportFluids.getTanks() > 0;
        }
        if (machine instanceof PumpMachine || machine instanceof QuantumTankMachine || machine instanceof DrumMachine) {
            return transferType == TRANSFER_FLUID;
        }
        if (machine instanceof QuantumChestMachine || machine instanceof CrateMachine) {
            return transferType == TRANSFER_ITEM;
        }
        return transferType == TRANSFER_ITEM ?
            machine instanceof ItemBusPartMachine bus && bus.getInventory().getHandlerIO() != IO.IN :
            machine instanceof FluidHatchPartMachine hatch && hatch.tank.getHandlerIO() != IO.IN;
    }

    @Override
    public void onAttached(ItemStack stack, @Nullable ServerPlayer player) {
        super.onAttached(stack, player);
        var target = stack.get(SFTDataComponents.WIRELESS_TRANSFER_TARGET);
        if (target != null) {
            dimensionId = target.pos().dimension().location().toString();
            targetPos = target.pos().pos();
            facing = target.side();
        }
        resolveTargetLevel();
        var machine = MetaMachine.getMachine(coverHolder.getLevel(), coverHolder.getBlockPos());
        if (machine instanceof SimpleTieredMachine simple) {
            var autoOutput = simple.getTrait(AutoOutputTrait.class);
            if (autoOutput != null) {
                if (transferType == TRANSFER_ITEM) {
                    autoOutput.setAllowAutoOutputItems(false);
                } else {
                    autoOutput.setAllowAutoOutputFluids(false);
                }
            }
        } else if (machine instanceof ItemBusPartMachine bus && transferType == TRANSFER_ITEM) {
            bus.setWorkingEnabled(false);
        } else if (machine instanceof FluidHatchPartMachine hatch && transferType == TRANSFER_FLUID) {
            hatch.setWorkingEnabled(false);
        }
        updateSubscription();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        resolveTargetLevel();
        updateSubscription();
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (subscription != null) {
            subscription.unsubscribe();
            subscription = null;
        }
        targetLevel = null;
    }

    @Override
    public void onRemoved() {
        super.onRemoved();
        onUnload();
    }

    private void resolveTargetLevel() {
        targetLevel = null;
        if (!(coverHolder.getLevel() instanceof ServerLevel level) || dimensionId == null) {
            return;
        }
        var id = ResourceLocation.tryParse(dimensionId);
        if (id != null) {
            targetLevel = level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id));
        }
    }

    private void updateSubscription() {
        if (targetLevel != null && targetPos != null && facing != null) {
            subscription = coverHolder.subscribeServerTick(subscription, this::update);
        }
    }

    private void update() {
        if (
            coverHolder.getOffsetTimer() % 5 != 0 || targetLevel == null ||
                !targetLevel.getChunkSource().hasChunk(
                    SectionPos.blockToSectionCoord(targetPos.getX()), SectionPos.blockToSectionCoord(targetPos.getZ())
                )
        ) {
            return;
        }
        if (transferType == TRANSFER_ITEM) {
            var source = coverHolder.getItemHandlerCap(attachedSide, false);
            GTTransferUtils.getItemHandler(targetLevel, targetPos, facing.getOpposite())
                .ifPresent(target -> GTTransferUtils.transferItemsFiltered(source, target, this::testItem));
        } else {
            var source = coverHolder.getFluidHandlerCap(attachedSide, false);
            FluidUtil.getFluidHandler(targetLevel, targetPos, facing.getOpposite()).ifPresent(
                target -> GTTransferUtils.transferFluidsFiltered(source, target, this::testFluid, Integer.MAX_VALUE)
            );
        }
    }

    protected boolean testItem(ItemStack stack) {
        return true;
    }

    protected boolean testFluid(FluidStack stack) {
        return true;
    }
}
