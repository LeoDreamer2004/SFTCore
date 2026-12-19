package org.leodreamer.sftcore.common.cover;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.TieredEnergyMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.capability.GTCapabilityHelper.getEnergyContainer;
import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class CreativeEnergyCover extends CoverBehavior {

    @Accent(SKY)
    @RegisterLanguage("Supplies energy at the attached machine's voltage")
    private static final String OUTPUT = "item.sftcore.creative_energy_cover.tooltip.output";

    @Accent(SAND)
    @RegisterLanguage("Install one per power-consuming single-block machine")
    private static final String INSTALLATION = "item.sftcore.creative_energy_cover.tooltip.installation";

    public static SFTTooltipsBuilder getTooltips() {
        return SFTTooltipsBuilder.of().component(OUTPUT).component(INSTALLATION).creativeOnly();
    }

    private static final int BUFFER_TICKS = 64;

    @Nullable
    private TickableSubscription subscription;

    @SaveField
    private long energyPerTick = GTValues.VEX[GTValues.LV];

    public CreativeEnergyCover(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide) {
        super(definition, coverHolder, attachedSide);
    }

    @Override
    public boolean canAttach() {
        if (!super.canAttach()) {
            return false;
        }
        var machine = getMachine();
        if (!(machine instanceof TieredEnergyMachine tiered) || tiered.energyContainer.getHandlerIO() != IO.IN) {
            return false;
        }
        return tiered.getCoverContainer().getCovers().stream().noneMatch(CreativeEnergyCover.class::isInstance);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        updateCoverSub();
    }

    @Override
    public void onRemoved() {
        super.onRemoved();
        if (subscription != null) {
            subscription.unsubscribe();
            subscription = null;
        }
    }

    @Override
    public void onAttached(ItemStack itemStack, @Nullable ServerPlayer player) {
        super.onAttached(itemStack, player);
        var machine = getMachine();
        if (machine instanceof TieredEnergyMachine tieredEnergyMachine) {
            energyPerTick = GTValues.VEX[tieredEnergyMachine.getTier()];
        }
        updateCoverSub();
    }

    private void updateCoverSub() {
        subscription = coverHolder.subscribeServerTick(subscription, this::updateEnergy);
    }

    private void updateEnergy() {
        var energyContainer = getEnergyContainer(coverHolder.getLevel(), coverHolder.getBlockPos(), attachedSide);
        if (energyContainer == null) {
            return;
        }
        long remaining = energyPerTick * BUFFER_TICKS - energyContainer.getEnergyStored();
        if (remaining > 0) {
            energyContainer.addEnergy(Math.min(remaining, energyPerTick));
        }
    }

    @Nullable
    private MetaMachine getMachine() {
        return MetaMachine.getMachine(coverHolder.getLevel(), coverHolder.getBlockPos());
    }
}
