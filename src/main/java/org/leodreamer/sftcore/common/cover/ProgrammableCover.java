package org.leodreamer.sftcore.common.cover;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class ProgrammableCover extends CoverBehavior {

    @Accent(SAND)
    @RegisterLanguage("Install one per single-block processing machine")
    private static final String INSTALLATION = "item.sftcore.programmable_cover.tooltip";

    public static SFTTooltipsBuilder getTooltips() {
        return SFTTooltipsBuilder.of().virtualCatalysts().component(INSTALLATION);
    }

    public ProgrammableCover(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide) {
        super(definition, coverHolder, attachedSide);
    }

    @Override
    public boolean canAttach() {
        var machine = MetaMachine.getMachine(coverHolder.getLevel(), coverHolder.getBlockPos());
        return super.canAttach() && machine instanceof SimpleTieredMachine tiered && isMissing(tiered);
    }

    public static boolean isMissing(SimpleTieredMachine machine) {
        for (var cover : machine.getCoverContainer().getCovers()) {
            if (cover instanceof ProgrammableCover) {
                return false;
            }
        }
        return true;
    }
}
