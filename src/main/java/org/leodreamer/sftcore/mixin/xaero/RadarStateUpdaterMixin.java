package org.leodreamer.sftcore.mixin.xaero;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.hud.category.setting.ObjectCategorySetting;
import xaero.hud.minimap.radar.state.RadarList;
import xaero.hud.minimap.radar.state.RadarStateUpdater;

import java.util.IdentityHashMap;
import java.util.Map;

@Pseudo
@Mixin(value = RadarStateUpdater.class, remap = false)
public abstract class RadarStateUpdaterMixin {

    @Unique
    private final Map<ObjectCategorySetting<?>, Map<RadarList, Object>> sftcore$settings = new IdentityHashMap<>();

    @Inject(method = "update", at = @At("HEAD"))
    private void sftcore$resetSettings(CallbackInfo ci) {
        sftcore$settings.values().forEach(Map::clear);
    }

    // A list pairs the local and server categories. Resolve inherited limits once per update, not per entity.
    @Redirect(
        method = "update", at = @At(
            value = "INVOKE",
            target = "Lxaero/hud/minimap/radar/state/RadarList;getEffective(Lxaero/hud/category/setting/ObjectCategorySetting;)Ljava/lang/Object;"
        )
    )
    private Object sftcore$resolveSetting(RadarList list, ObjectCategorySetting<?> setting) {
        var values = sftcore$settings.computeIfAbsent(setting, key -> new IdentityHashMap<>());
        var value = values.get(list);
        if (value == null) {
            value = list.getEffective(setting);
            values.put(list, value);
        }
        return value;
    }
}
