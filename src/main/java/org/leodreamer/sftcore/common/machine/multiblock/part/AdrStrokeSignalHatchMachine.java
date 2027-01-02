package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.common.block.ParamagneticSaltCoreBlock.Phase;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredPartMachine;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;

public final class AdrStrokeSignalHatchMachine extends TieredPartMachine {

    public enum Stroke implements StringRepresentable {

        IDLE,
        CLOSE,
        OPEN;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final EnumProperty<Stroke> STROKE = EnumProperty.create("stroke", Stroke.class);

    public AdrStrokeSignalHatchMachine(BlockEntityCreationInfo info) {
        super(info, definitionOf(info).getTier());
    }

    @Override
    public boolean canShared(MultiblockControllerMachine controller, String substructureName) {
        return false;
    }

    @Override
    public void removedFromController(MultiblockControllerMachine controller) {
        super.removedFromController(controller);
        indicate(Phase.IDLE);
    }

    public void indicate(Phase phase) {
        var stroke = switch (phase) {
            case IDLE -> Stroke.IDLE;
            case MAGNETIZING -> Stroke.CLOSE;
            case DEMAGNETIZING -> Stroke.OPEN;
        };
        var state = getRenderState();
        if (state.getValue(STROKE) != stroke) {
            setRenderState(state.setValue(STROKE, stroke));
            notifyBlockUpdate();
        }
    }

    @Override
    public boolean canConnectRedstone(@Nullable Direction side) {
        return side != null && (getCoverContainer().getCoverAtSide(side) == null || super.canConnectRedstone(side));
    }

    @Override
    public int getOutputSignal(@Nullable Direction side) {
        if (
            side != null && getRenderState().getValue(STROKE) == Stroke.CLOSE &&
                getCoverContainer().getCoverAtSide(side.getOpposite()) == null
        ) {
            return 15;
        }
        return super.getOutputSignal(side);
    }
}
