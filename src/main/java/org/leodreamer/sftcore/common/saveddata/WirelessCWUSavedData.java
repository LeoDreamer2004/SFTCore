package org.leodreamer.sftcore.common.saveddata;

import org.leodreamer.sftcore.api.wireless.cwu.WirelessCWUContainer;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WirelessCWUSavedData extends SavedData {

    public static WirelessCWUSavedData INSTANCE;

    public static WirelessCWUSavedData getOrCreate(ServerLevel serverLevel) {
        return serverLevel.getDataStorage().computeIfAbsent(
            new Factory<>(WirelessCWUSavedData::new, (tag, provider) -> new WirelessCWUSavedData(tag)),
            "sftcore_wireless_cwu"
        );
    }

    public final Map<UUID, WirelessCWUContainer> containerMap = new HashMap<>();

    public WirelessCWUSavedData() {}

    public WirelessCWUSavedData(CompoundTag tag) {
        var allCWU = tag.getList("allCWU", Tag.TAG_COMPOUND);
        for (int i = 0; i < allCWU.size(); i++) {
            var container = readTag(allCWU.getCompound(i));
            containerMap.put(container.getUUID(), container);
        }
    }

    @Override
    public CompoundTag save(CompoundTag compoundTag, HolderLookup.Provider provider) {
        var allcwu = new ListTag();
        for (var container : containerMap.values()) {
            var engTag = toTag(container);
            if (engTag.isEmpty()) {
                continue;
            }
            allcwu.add(engTag);
        }
        compoundTag.put("allCWU", allcwu);
        return compoundTag;
    }

    protected WirelessCWUContainer readTag(CompoundTag engTag) {
        var uuid = engTag.getUUID("uuid");
        return new WirelessCWUContainer(uuid);
    }

    protected CompoundTag toTag(WirelessCWUContainer container) {
        var engTag = new CompoundTag();
        engTag.putUUID("uuid", container.getUUID());
        return engTag;
    }
}
