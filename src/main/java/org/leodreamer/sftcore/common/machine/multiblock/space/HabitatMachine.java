package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;
import org.leodreamer.sftcore.api.machine.modular.ModularUnitMachine;
import org.leodreamer.sftcore.common.block.AirlockBlock;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.dimension.space.EuropaStorm;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.multiblock.MultiblockWorldSavedData;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.EnumSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@DataGenScanned
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class HabitatMachine extends ModularUnitMachine implements SpaceNetwork.Member {

    @RegisterLanguage("Vacuum: pressurized habitat required")
    private static final String VACUUM = "gui.sftcore.habitat.vacuum";
    @RegisterLanguage("Workshop pressurized")
    private static final String PRESSURIZED = "gui.sftcore.habitat.pressurized";
    @RegisterLanguage("Airlock unsealed")
    private static final String UNSEALED = "gui.sftcore.habitat.unsealed";
    @RegisterLanguage("Habitat partly unloaded")
    private static final String UNLOADED = "gui.sftcore.habitat.unloaded";
    @RegisterLanguage("Jovian field: %s T")
    private static final String FIELD = "gui.sftcore.habitat.field";

    public static final Component VACUUM_REASON = Component.translatable(VACUUM).withStyle(ChatFormatting.RED);
    private static final AttachmentType<Long2ObjectOpenHashMap<HabitatMachine>> WORKSHOPS = AttachmentType
        .<Long2ObjectOpenHashMap<HabitatMachine>>builder(() -> new Long2ObjectOpenHashMap<>()).build();

    private final boolean shielded;
    private final LongOpenHashSet unloaded = new LongOpenHashSet(4);
    private @Nullable HabitatVolume workshop;
    private @Nullable TickableSubscription cooling;
    private Pressure pressure = Pressure.OFFLINE;
    private boolean stabilized;

    public HabitatMachine(BlockEntityCreationInfo info, boolean shielded) {
        super(info, (shielded ? SpaceNetwork.OUTPOST : SpaceNetwork.ORBIT).link());
        this.shielded = shielded;
    }

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("habitat_workshops"), () -> WORKSHOPS);
    }

    // A shell chunk may unload while the controller and an entire row of machines stay loaded.
    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        chunkChanged(event, false);
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        chunkChanged(event, true);
    }

    private static void chunkChanged(ChunkEvent event, boolean loaded) {
        if (
            !(event.getLevel() instanceof ServerLevel level) || !level.hasData(WORKSHOPS) ||
                level.getData(WORKSHOPS).isEmpty()
        ) {
            return;
        }
        var chunk = event.getChunk().getPos();
        for (var pattern : MultiblockWorldSavedData.getOrCreate(level).getPatternsInChunk(chunk)) {
            if (pattern.getController() instanceof HabitatMachine habitat && habitat.workshop != null) {
                if (!loaded && habitat.unloaded.add(chunk.toLong())) {
                    habitat.refreshPressure();
                } else if (loaded && habitat.unloaded.remove(chunk.toLong())) {
                    habitat.scheduleForNextServerTick(habitat::refreshPressure);
                }
            }
        }
    }

    public static boolean isPressurized(Level level, BlockPos pos) {
        var habitat = level.getData(WORKSHOPS).get(pos.asLong());
        return habitat != null && habitat.pressure == Pressure.READY;
    }

    public static float magneticField(Level level, BlockPos pos) {
        if (level.dimension() != SFTDimensions.EUROPA) {
            return 0;
        }
        var habitat = level.getData(WORKSHOPS).get(pos.asLong());
        return habitat != null && habitat.pressure == Pressure.READY && habitat.shielded ? habitat.fieldTesla() : 0;
    }

    private float fieldTesla() {
        return stabilized ? FluxReservoirMachine.STRENGTH : EuropaStorm.fieldTesla(getLevel().getGameTime());
    }

    @Override
    public void createStructurePatterns() {
        super.createStructurePatterns();
        patternStates.put(DEFAULT_STRUCTURE, new HabitatPattern());
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        if (DEFAULT_STRUCTURE.equals(name) && isFormed() && getLevel() instanceof ServerLevel serverLevel) {
            var pattern = getDefaultPatternState();
            if (workshop == null || pattern.getState() == PatternState.CheckState.VALID_UNCACHED) {
                release();
                workshop = HabitatVolume.from(pattern);
                if (workshop != null) {
                    var index = serverLevel.getData(WORKSHOPS);
                    for (long pos : workshop.cells) {
                        index.put(pos, this);
                    }
                }
                refreshPressure();
            }
        }
    }

    @Override
    public void invalidateStructure(String name) {
        if (DEFAULT_STRUCTURE.equals(name)) {
            release();
        }
        super.invalidateStructure(name);
    }

    @Override
    public void onUnload() {
        release();
        super.onUnload();
    }

    private void release() {
        if (workshop != null) {
            var index = getLevel().getData(WORKSHOPS);
            for (long pos : workshop.cells) {
                index.remove(pos, this);
            }
            workshop = null;
        }
        stopCooling();
        unloaded.clear();
        pressure = Pressure.OFFLINE;
    }

    @Override
    public void onNetworkChanged(ModularNetwork network) {
        updateField(network);
        refreshPressure();
    }

    void updateField(ModularNetwork network) {
        stabilized = shielded && network.enabled() && network.members().stream()
            .anyMatch(member -> member instanceof FluxReservoirMachine reservoir && reservoir.stabilizing());
    }

    private void refreshPressure() {
        if (!isFormed() || isRemoved() || !getModularNetwork().enabled()) {
            pressure = Pressure.OFFLINE;
        } else if (!unloaded.isEmpty()) {
            pressure = Pressure.PARTIAL;
        } else if (workshop == null || !workshop.sealed(getDefaultPatternState())) {
            pressure = Pressure.LEAK;
        } else if (shielded) {
            pressure = Pressure.READY;
        } else {
            cooling = subscribeServerTick(cooling, this::reserveCooling);
            reserveCooling();
            return;
        }
        stopCooling();
        SpaceNetwork.setActive(this, pressure == Pressure.READY);
    }

    private void reserveCooling() {
        var next = StationHeat.request(this, 4) ? Pressure.READY : Pressure.OVERHEATED;
        if (pressure != next) {
            pressure = next;
            SpaceNetwork.setActive(this, pressure == Pressure.READY);
        }
    }

    private void stopCooling() {
        if (cooling != null) {
            cooling.unsubscribe();
            cooling = null;
        }
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = new ArrayList<>(super.getWidgetsForDisplay(syncManager));
        var status = new EnumSyncValue<>(Pressure.class, () -> pressure);
        syncManager.syncValue("habitatPressure", status);
        widgets.add(
            Text.dynamic(() -> status.getValue().text).asWidget()
                .setEnabledIf(w -> status.getValue() != Pressure.OFFLINE)
        );
        if (shielded && getLevel().dimension() == SFTDimensions.EUROPA) {
            var steady = new BooleanSyncValue(() -> stabilized);
            syncManager.syncValue("habitatSteady", steady);
            widgets.add(
                Text.dynamic(
                    () -> Component.translatable(
                        FIELD, steady.getBoolValue() ? FluxReservoirMachine.STRENGTH :
                            Math.round(EuropaStorm.fieldTesla(getLevel().getGameTime()) * 100) / 100.0F
                    ).withStyle(ChatFormatting.AQUA)
                ).asWidget().setEnabledIf(w -> status.getValue() == Pressure.READY)
            );
        }
        return widgets;
    }

    private enum Pressure {

        OFFLINE(Component.empty()),
        PARTIAL(Component.translatable(UNLOADED).withStyle(ChatFormatting.RED)),
        LEAK(Component.translatable(UNSEALED).withStyle(ChatFormatting.RED)),
        OVERHEATED(Component.translatable(StationHeat.OVERLOAD).withStyle(ChatFormatting.YELLOW)),
        READY(Component.translatable(PRESSURIZED).withStyle(ChatFormatting.GREEN));

        private final Component text;

        Pressure(Component text) {
            this.text = text;
        }
    }

    private static final class HabitatPattern extends PatternState {

        @Override
        public void onBlockStateChanged(BlockPos pos, BlockState before, BlockState after) {
            if (before.getBlock() instanceof AirlockBlock && after.is(before.getBlock()) && isFormed()) {
                var cached = getCache().getOrDefault(pos.asLong(), BlockInfo.EMPTY);
                if (cached != BlockInfo.EMPTY && getController() instanceof HabitatMachine habitat) {
                    getCache().put(pos.asLong(), cached.withBlockState(after));
                    if (
                        after.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER &&
                            before.getValue(DoorBlock.OPEN) != after.getValue(DoorBlock.OPEN)
                    ) {
                        habitat.refreshPressure();
                    }
                }
                return;
            }
            super.onBlockStateChanged(pos, before, after);
        }
    }
}
