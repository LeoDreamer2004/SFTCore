package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import static com.gregtechceu.gtceu.api.GTValues.UHV;
import static com.gregtechceu.gtceu.api.GTValues.VA;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.MANTLE_EXTRACTOR_RECIPES;

public final class MantleExtractorMachine extends MercuryMachine {

    public static final int ORE_PER_CYCLE = 16;
    public static final int CYCLE_SECONDS = 10;

    public MantleExtractorMachine(BlockEntityCreationInfo info) {
        super(info, false, MantleExtractorMachine::extract);
    }

    private static GTRecipe extract() {
        return SFTRecipeBuilder.of("mantle_ore", MANTLE_EXTRACTOR_RECIPES)
            .outputItems(SFTBlocks.MANTLE_ORE.asStack(ORE_PER_CYCLE))
            .EUt(VA[UHV]).duration(CYCLE_SECONDS * 20).build();
    }
}
