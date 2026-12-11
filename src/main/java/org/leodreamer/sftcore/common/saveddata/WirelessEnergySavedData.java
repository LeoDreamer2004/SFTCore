package org.leodreamer.sftcore.common.saveddata;

import org.leodreamer.sftcore.api.wireless.energy.WirelessEnergyContainer;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WirelessEnergySavedData extends SavedData {

    public static WirelessEnergySavedData INSTANCE;

    public static WirelessEnergySavedData getOrCreate(ServerLevel serverLevel) {
        return serverLevel.getDataStorage().computeIfAbsent(
            new Factory<>(WirelessEnergySavedData::new, (tag, provider) -> new WirelessEnergySavedData(tag)),
            "sftcore_wireless_energy"
        );
    }

    public final Map<UUID, WirelessEnergyContainer> containerMap = new HashMap<>();

    public WirelessEnergySavedData() {}

    public WirelessEnergySavedData(CompoundTag tag) {
        var allEnergy = tag.getList("allEnergy", Tag.TAG_COMPOUND);
        for (int i = 0; i < allEnergy.size(); i++) {
            var container = readTag(allEnergy.getCompound(i));
            containerMap.put(container.getUUID(), container);
        }
    }

    @Override
    public CompoundTag save(CompoundTag compoundTag, HolderLookup.Provider provider) {
        var allEnergy = new ListTag();
        for (var container : containerMap.values()) {
            var engTag = toTag(container);
            if (engTag.isEmpty()) {
                continue;
            }
            allEnergy.add(engTag);
        }
        compoundTag.put("allEnergy", allEnergy);
        return compoundTag;
    }

    protected WirelessEnergyContainer readTag(CompoundTag engTag) {
        var uuid = engTag.getUUID("uuid");
        String en = engTag.getString("energy");
        String ra = engTag.getString("rate");
        var energy = en.isEmpty() ? BigInteger.ZERO : new BigInteger(en, 16);
        var rate = ra.isEmpty() ? BigInteger.ZERO : new BigInteger(ra, 16);
        var bindPos = readGlobalPos(engTag.getString("dimension"), engTag.getLong("pos"));
        return new WirelessEnergyContainer(uuid, energy, rate, bindPos);
    }

    protected CompoundTag toTag(WirelessEnergyContainer container) {
        var engTag = new CompoundTag();
        var storage = container.getStorage();
        if (storage.compareTo(BigInteger.ZERO) > 0) {
            engTag.putString("energy", storage.toString(16));
        }
        var rate = container.getRate();
        if (rate.compareTo(BigInteger.ZERO) > 0) {
            engTag.putString("rate", rate.toString(16));
        }
        var bindPos = container.getBindPos();
        if (bindPos != null) {
            engTag.putString("dimension", bindPos.dimension().location().toString());
            engTag.putLong("pos", bindPos.pos().asLong());
        }
        if (!engTag.isEmpty()) {
            engTag.putUUID("uuid", container.getUUID());
        }
        return engTag;
    }

    @Nullable
    private static GlobalPos readGlobalPos(String dimension, long pos) {
        if (dimension.isEmpty()) {
            return null;
        }
        if (pos == 0) {
            return null;
        }
        var key = ResourceLocation.tryParse(dimension);
        if (key == null) {
            return null;
        }
        return GlobalPos.of(ResourceKey.create(Registries.DIMENSION, key), BlockPos.of(pos));
    }
}
