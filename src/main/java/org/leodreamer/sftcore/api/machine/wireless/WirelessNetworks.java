package org.leodreamer.sftcore.api.machine.wireless;

import org.leodreamer.sftcore.api.machine.wireless.cwu.WirelessCWUContainer;
import org.leodreamer.sftcore.api.machine.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.common.machine.multiblock.space.SpaceRoutes;
import org.leodreamer.sftcore.util.TeamUtils;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public final class WirelessNetworks extends SavedData {

    private static final Codec<BigInteger> BALANCE = Codec.STRING.comapFlatMap(value -> {
        try {
            var amount = new BigInteger(value);
            if (amount.signum() >= 0) {
                return DataResult.success(amount);
            }
        } catch (NumberFormatException ignored) {}
        return DataResult.error(() -> "Invalid wireless balance: " + value);
    }, BigInteger::toString);

    private record Account(BigInteger balance, Optional<GlobalPos> binding) {

        static final Codec<Account> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                BALANCE.fieldOf("balance").forGetter(Account::balance),
                GlobalPos.CODEC.optionalFieldOf("binding").forGetter(Account::binding)
            ).apply(instance, Account::new)
        );
    }

    private static final Codec<Map<UUID, Account>> ACCOUNTS = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Account.CODEC);
    private static final Factory<WirelessNetworks> FACTORY = new Factory<>(
        WirelessNetworks::new, WirelessNetworks::load
    );

    private final Map<UUID, WirelessEnergyContainer> energy = new HashMap<>();
    private final Map<UUID, WirelessCWUContainer> computation = new HashMap<>();

    private WirelessNetworks() {}

    public static WirelessNetworks get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, "sftcore_wireless_networks");
    }

    public WirelessEnergyContainer energy(UUID owner) {
        return account(TeamUtils.getTeamUUID(owner));
    }

    /** A gate extends the existing grid. It never moves, copies or partitions the team's balance. */
    public @Nullable WirelessEnergyContainer energyAt(ServerLevel level, UUID owner) {
        var team = TeamUtils.getTeamUUID(owner);
        var grid = account(team);
        var home = grid.home();
        return level.dimension() == home || SpaceRoutes.supplies(level, team, home) ? grid : null;
    }

    private WirelessEnergyContainer account(UUID team) {
        return energy.computeIfAbsent(team, id -> new WirelessEnergyContainer(this::setDirty, BigInteger.ZERO, null));
    }

    public WirelessCWUContainer computation(UUID owner) {
        return computation.computeIfAbsent(TeamUtils.getTeamUUID(owner), id -> new WirelessCWUContainer());
    }

    public void changeTeam(UUID owner, UUID previousTeam, UUID newTeam) {
        var previous = computation.get(previousTeam);
        if (previous != null && !previousTeam.equals(newTeam)) {
            previous.moveTransmitters(owner, computation.computeIfAbsent(newTeam, id -> new WirelessCWUContainer()));
        }
    }

    public Stream<WirelessStats> energyStats() {
        return energy.values().stream().map(WirelessEnergyContainer::getStats);
    }

    public Stream<WirelessStats> computationStats() {
        return computation.values().stream().map(WirelessCWUContainer::getStats);
    }

    public void tick(MinecraftServer server) {
        for (var container : energy.values()) {
            if (container.getRate().signum() == 0 || server.getTickCount() % 200 == 0) {
                container.refreshRate(server);
            }
            container.getStats().tick();
        }
        computationStats().forEach(WirelessStats::tick);
    }

    private static WirelessNetworks load(CompoundTag tag, HolderLookup.Provider provider) {
        var networks = new WirelessNetworks();
        ACCOUNTS.parse(NbtOps.INSTANCE, tag).getOrThrow().forEach(
            (team, account) -> networks.energy.put(
                team, new WirelessEnergyContainer(
                    networks::setDirty, account.balance(),
                    account.binding().orElse(null)
                )
            )
        );
        return networks;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        var accounts = new HashMap<UUID, Account>();
        energy.forEach((team, network) -> {
            if (network.getStorage().signum() != 0 || network.getBindPos() != null) {
                accounts.put(team, new Account(network.getStorage(), Optional.ofNullable(network.getBindPos())));
            }
        });
        return (CompoundTag) ACCOUNTS.encodeStart(NbtOps.INSTANCE, accounts).getOrThrow();
    }
}
