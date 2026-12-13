package org.leodreamer.sftcore.integration.ponder;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.integration.ponder.api.SFTStoryBoard;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup;
import org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag;
import org.leodreamer.sftcore.util.RLUtils;
import org.leodreamer.sftcore.util.ReflectUtils;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class SFTPonderScenes {

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        ReflectUtils.getClassesWithAnnotation(PonderSceneScanned.class).stream()
            .flatMap(clazz -> Arrays.stream(clazz.getDeclaredMethods()))
            .filter(method -> method.isAnnotationPresent(PonderScene.class))
            .sorted(Comparator.comparingInt(method -> method.getAnnotation(PonderScene.class).order()))
            .forEach(method -> registerOn(helper, method));
    }

    private static void registerOn(PonderSceneRegistrationHelper<ResourceLocation> helper, Method method) {
        var scene = method.getAnnotation(PonderScene.class);
        var methodTags = Stream.of(method.getDeclaringClass(), method)
            .map(element -> element.getAnnotation(WithPonderTags.class))
            .filter(Objects::nonNull)
            .flatMap(tags -> Arrays.stream(tags.value()))
            .map(SFTPonderTag::getRl)
            .toArray(ResourceLocation[]::new);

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
            .addStoryBoard(scene.file(), func, methodTags);
    }
}
