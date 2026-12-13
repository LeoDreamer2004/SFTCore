package org.leodreamer.sftcore.integration.ponder.api;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.createmod.ponder.api.scene.PonderStoryBoard;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@FunctionalInterface
public interface SFTStoryBoard extends PonderStoryBoard {

    void program(SFTSceneBuilder scene, SceneBuildingUtil util);

    @Override
    default void program(SceneBuilder scene, SceneBuildingUtil util) {
        program(new SFTSceneBuilder(scene), util);
    }
}
