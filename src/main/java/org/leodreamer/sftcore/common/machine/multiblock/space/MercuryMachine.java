package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularMultiblockMachine;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.dimension.space.MercuryEnvironment;
import org.leodreamer.sftcore.common.machine.trait.SFTRecipeLogic;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.ChatFormatting;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;

import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

/** The controller's longitude matters, not the core's: an outpost may span the terminator. */
@DataGenScanned
abstract class MercuryMachine extends ModularMultiblockMachine implements SpaceNetwork.Member {

    @RegisterLanguage("Requires Mercury")
    private static final String MERCURY = "gui.sftcore.space.requires_mercury";
    @RegisterLanguage("Requires Mercury's dayside")
    private static final String DAYSIDE = "gui.sftcore.space.requires_mercury_day";

    private final boolean solar;

    MercuryMachine(BlockEntityCreationInfo info, boolean solar, RecipeLogic logic) {
        super(info, SpaceNetwork.OUTPOST.link(), logic);
        this.solar = solar;
    }

    MercuryMachine(BlockEntityCreationInfo info, boolean solar, Supplier<GTRecipe> cycle) {
        this(info, solar, new CollectionLogic(cycle));
    }

    private boolean validLocation() {
        var level = getLevel();
        return level != null && level.dimension() == SFTDimensions.MERCURY &&
            (!solar || MercuryEnvironment.zone(getBlockPos().getX()) == MercuryEnvironment.Zone.DAY);
    }

    @Override
    public boolean isRecipeLogicAvailable() {
        return super.isRecipeLogicAvailable() && validLocation();
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        widgets.add(
            Text.lang(solar ? DAYSIDE : MERCURY).withStyle(ChatFormatting.YELLOW)
                .asWidget().setEnabledIf(widget -> isFormed() && !validLocation())
        );
        return widgets;
    }

    /** These harvesters have no searchable input. GT still validates the output space and pays each working tick. */
    private static final class CollectionLogic extends SFTRecipeLogic {

        private final Supplier<GTRecipe> cycle;

        private CollectionLogic(Supplier<GTRecipe> cycle) {
            this.cycle = cycle;
        }

        @Override
        public Iterator<GTRecipe> searchRecipe() {
            return List.of(cycle.get()).iterator();
        }
    }
}
