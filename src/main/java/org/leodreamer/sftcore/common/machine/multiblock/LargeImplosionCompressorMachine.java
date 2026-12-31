package org.leodreamer.sftcore.common.machine.multiblock;

import org.leodreamer.sftcore.api.machine.modular.ModularMultiblockMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class LargeImplosionCompressorMachine extends ModularMultiblockMachine {

    public static final IntegerProperty FRONT = IntegerProperty.create("implosion_front", 1, 3);

    public LargeImplosionCompressorMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    protected void onModuleTierChanged(int tier) {
        // The unformed controller has the same face as the base chamber.
        setRenderState(getRenderState().setValue(FRONT, Math.max(1, tier)));
    }
}
