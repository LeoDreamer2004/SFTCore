package org.leodreamer.sftcore.common.machine.multiblock.magnetic;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.machine.multiblock.space.HabitatMachine;
import org.leodreamer.sftcore.common.recipe.condition.MagneticFieldCondition;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Level-local index. No chunk lookups, block scans or per-cell packets are needed for a field reading. */
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class MagneticFields {

    public static final int SUPERFIELD_TESLA = 16;

    private static final AttachmentType<MagneticFields> INDEX = AttachmentType.builder(MagneticFields::new).build();
    private final Long2ObjectOpenHashMap<List<MagneticHallMachine>> chunks = new Long2ObjectOpenHashMap<>();

    private MagneticFields() {}

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("magnetic_fields"), () -> INDEX);
    }

    static void add(MagneticHallMachine hall) {
        index(hall, true);
    }

    static void remove(MagneticHallMachine hall) {
        index(hall, false);
    }

    private static void index(MagneticHallMachine hall, boolean add) {
        var chunks = hall.getLevel().getData(INDEX).chunks;
        var pos = hall.getBlockPos();
        // Cover every horizontal facing, even during initial client sync and rotations.
        int reach = 2 * (MagneticField.RADIUS + 1);
        for (int x = (pos.getX() - reach) >> 4; x <= (pos.getX() + reach) >> 4; x++) {
            for (int z = (pos.getZ() - reach) >> 4; z <= (pos.getZ() + reach) >> 4; z++) {
                long key = ChunkPos.asLong(x, z);
                if (add) {
                    var halls = chunks.computeIfAbsent(key, ignored -> new ArrayList<>(1));
                    if (!halls.contains(hall)) {
                        halls.add(hall);
                    }
                } else {
                    var halls = chunks.get(key);
                    if (halls != null && halls.remove(hall) && halls.isEmpty()) {
                        chunks.remove(key);
                    }
                }
            }
        }
    }

    public static @Nullable MagneticField at(Level level, BlockPos pos) {
        var hall = availableHall(level, pos);
        return hall == null ? null : hall.field();
    }

    // A paused hall retains its excitation for resumption, but cannot supply another workshop in the meantime.
    private static @Nullable MagneticHallMachine availableHall(Level level, BlockPos pos) {
        var hall = controllerAt(level, pos);
        if (
            hall != null && !level.isClientSide() && SFTDimensions.isVacuum(level) &&
                !HabitatMachine.isPressurized(level, hall.getBlockPos())
        ) {
            return null;
        }
        return hall;
    }

    public static boolean check(GTRecipe recipe, RecipeLogic logic, MagneticFieldCondition condition) {
        var machine = logic.getMachine();
        var level = machine.getLevel();
        if (level == null) {
            return false;
        }
        var pos = machine.getBlockPos();
        float ambient = HabitatMachine.magneticField(level, pos);
        if (ambient > condition.getMax()) {
            return false;
        }
        var hall = availableHall(level, pos);
        if (condition.getProfile() == FieldProfile.ANY && ambient >= condition.getMin()) {
            return hall == null || hall.field().excitation() <= condition.getMaxExcitation();
        }
        return hall != null && hall.checkField(recipe, logic, condition);
    }

    /** Called only after a successful GT work step, so any required profile has already been verified. */
    public static boolean accelerates(MetaMachine machine, GTRecipe recipe) {
        var level = machine.getLevel();
        if (level == null || level.dimension() != SFTDimensions.EUROPA) {
            return false;
        }
        boolean required = false;
        for (var condition : recipe.conditions) {
            if (condition instanceof MagneticFieldCondition field) {
                if (field.isReverse() || field.hasUpperBound()) {
                    return false;
                }
                required = true;
            }
        }
        return required && HabitatMachine.magneticField(level, machine.getBlockPos()) >= SUPERFIELD_TESLA;
    }

    public static @Nullable MagneticHallMachine controllerAt(Level level, BlockPos pos) {
        var halls = level.getData(INDEX).chunks.get(ChunkPos.asLong(pos));
        if (halls != null) {
            for (var hall : halls) {
                if (!hall.isRemoved() && hall.isFormed() && hall.includes(pos)) {
                    return hall;
                }
            }
        }
        return null;
    }
}
