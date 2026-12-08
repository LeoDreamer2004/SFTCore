package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.client.resource.ResourceReloadCache;

import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.util.Unit;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Mixin(ReloadableResourceManager.class)
public class ReloadableResourceManagerMixin {

    @Shadow
    @Final
    private PackType type;

    @WrapMethod(method = "createReload")
    private ReloadInstance sftcore$cacheDuringReload(
        Executor backgroundExecutor, Executor gameExecutor, CompletableFuture<Unit> waitingFor,
        List<PackResources> resourcePacks,
        Operation<ReloadInstance> original
    ) {
        if (type != PackType.CLIENT_RESOURCES) {
            return original.call(backgroundExecutor, gameExecutor, waitingFor, resourcePacks);
        }
        var session = ResourceReloadCache.begin();
        try {
            var reload = original.call(backgroundExecutor, gameExecutor, waitingFor, resourcePacks);
            reload.done().whenComplete((result, error) -> ResourceReloadCache.end(session));
            return reload;
        } catch (RuntimeException | Error error) {
            ResourceReloadCache.end(session);
            throw error;
        }
    }
}
