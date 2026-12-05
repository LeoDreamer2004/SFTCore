package org.leodreamer.sftcore.integration.ponder;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.integration.ponder.api.SFTGeneralStoryBoard;
import org.leodreamer.sftcore.integration.ponder.api.SFTStoryBoard;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup;
import org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag;
import org.leodreamer.sftcore.util.RLUtils;
import org.leodreamer.sftcore.util.ReflectUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;

public class SFTPonderScenes {

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        for (var clazz : ReflectUtils.getClassesWithAnnotation(PonderSceneScanned.class)) {
            var withTags = clazz.getAnnotation(WithPonderTags.class);
            var tags = withTags == null ? new ArrayList<SFTPonderTag>() : Arrays.asList(withTags.value());

            for (var method : clazz.getDeclaredMethods()) {
                var scene = method.getAnnotation(PonderScene.class);
                if (scene == null) {
                    continue;
                }
                registerOn(helper, method, new ArrayList<>(tags));
            }
        }
    }

    public static void registerOn(PonderSceneRegistrationHelper<ResourceLocation> helper, Method method, ArrayList<SFTPonderTag> classTags) {
        var scene = method.getAnnotation(PonderScene.class);
        if (scene == null) {
            return;
        }
        var schematic = scene.file();

        var extraTags = method.getAnnotation(WithPonderTags.class);
        if (extraTags != null) {
            classTags.addAll(Arrays.asList(extraTags.value()));
        }
        var methodTags = classTags.stream().map(SFTPonderTag::getRl).toArray(ResourceLocation[]::new);

        SFTStoryBoard func = (builder, util) -> {
            try {
                method.invoke(null, builder, util);
            } catch (IllegalAccessException | InvocationTargetException e) {
                SFTCore.LOGGER.error(
                    "Failed to invoke ponder scene method {}: {}", method.getName(), e
                );
                SFTCore.LOGGER.error(
                    "Expected a static method BiConsumer<SFTSceneBuilder, SceneBuildingUtil>"
                );
            }
        };

        var components = Arrays.stream(scene.groups())
            .map(SFTPonderGroup::getComponents)
            .flatMap(Arrays::stream)
            .map(RLUtils::getItemRL)
            .toList();

        helper.forComponents(components)
            .addStoryBoard(schematic, new SFTGeneralStoryBoard(func, schematic), methodTags);
    }
}
