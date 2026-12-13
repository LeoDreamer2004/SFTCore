package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PonderPowerDemo {

    public static final BlockPos TURBINE = new BlockPos(6, 1, 4);
    public static final BlockPos LATHE = TURBINE.west(5);

    private PonderPowerDemo() {}

    public static PonderPowerLine setup(SFTSceneBuilder scene, SceneBuildingUtil util, int supply, int load) {
        scene.setSceneOffsetY(-0.5f);
        scene.scaleSceneView(0.82f);
        scene.showBasePlate(8, 3);
        placeMachine(scene, TURBINE, GTMachines.STEAM_TURBINE[supply].getBlock(), Direction.WEST);
        placeMachine(scene, LATHE, GTMachines.LATHE[load].getBlock(), Direction.NORTH);
        scene.world().showSection(util.select().position(TURBINE).add(util.select().position(LATHE)), Direction.DOWN);
        scene.idle(18);
        return new PonderPowerLine(TURBINE, LATHE);
    }
}
