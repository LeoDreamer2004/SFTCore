package org.leodreamer.sftcore.common.advancement;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.advancement.trigger.*;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.ActiveTransformerMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.CentralMonitorMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.CleanroomMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.generator.LargeCombustionEngineMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.generator.LargeTurbineMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.MaintenanceHatchPartMachine;

import net.minecraft.core.registries.Registries;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class SFTCriteriaTriggers {

    // spotless:off
    public static final FormedGTMultiblockTrigger FORMED_GT_MULTIBLOCK =
        new FormedGTMultiblockTrigger();
    public static final SimpleGTMachineTrigger<MultiblockControllerMachine> SHARED_MULTIBLOCK_PART =
        new SimpleGTMachineTrigger<>("shared_multiblock_part");
    public static final RecipeExecutedTrigger RECIPE_EXECUTED =
        new RecipeExecutedTrigger();
    public static final WireBurnedTrigger WIRE_BURNED =
        new WireBurnedTrigger();
    public static final SimpleGTMachineTrigger<MetaMachine> MACHINE_EXPLODED =
        new SimpleGTMachineTrigger<>("machine_exploded");
    public static final SimpleGTMachineTrigger<MaintenanceHatchPartMachine> DUCT_TAPED_MAINTENANCE =
        new SimpleGTMachineTrigger<>("duct_taped_maintenance");
    public static final SimpleGTMachineTrigger<CleanroomMachine> MAX_CLEANROOM_CLEAN =
        new SimpleGTMachineTrigger<>("max_cleanroom_clean");
    public static final SimpleGTMachineTrigger<ActiveTransformerMachine> ACTIVE_TRANSFORMER_LASER =
        new SimpleGTMachineTrigger<>("active_transformer_laser");
    public static final SimpleAnyTrigger ULTIMATE_BATTERY_FULL =
        new SimpleAnyTrigger("ultimate_battery_full");
    public static final SimpleGTMachineTrigger<LargeCombustionEngineMachine> OXYGEN_BOOSTED_COMBUSTION =
        new SimpleGTMachineTrigger<>("oxygen_combustion_engine");
    public static final SimpleGTMachineTrigger<CentralMonitorMachine> CENTRAL_MONITOR_MODULE_INSTALLED =
        new SimpleGTMachineTrigger<>("central_monitor_module_installed");
    public static final SimpleGTMachineTrigger<LargeTurbineMachine> LARGE_TURBINE_FULL_SPEED =
        new SimpleGTMachineTrigger<>("large_turbine_full_speed");
    // spotless:on

    private SFTCriteriaTriggers() {}

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.TRIGGER_TYPE, helper -> {
            helper.register(FormedGTMultiblockTrigger.ID, FORMED_GT_MULTIBLOCK);
            helper.register(SHARED_MULTIBLOCK_PART.getId(), SHARED_MULTIBLOCK_PART);
            helper.register(RecipeExecutedTrigger.ID, RECIPE_EXECUTED);
            helper.register(WireBurnedTrigger.ID, WIRE_BURNED);
            helper.register(MACHINE_EXPLODED.getId(), MACHINE_EXPLODED);
            helper.register(DUCT_TAPED_MAINTENANCE.getId(), DUCT_TAPED_MAINTENANCE);
            helper.register(MAX_CLEANROOM_CLEAN.getId(), MAX_CLEANROOM_CLEAN);
            helper.register(ACTIVE_TRANSFORMER_LASER.getId(), ACTIVE_TRANSFORMER_LASER);
            helper.register(ULTIMATE_BATTERY_FULL.getId(), ULTIMATE_BATTERY_FULL);
            helper.register(OXYGEN_BOOSTED_COMBUSTION.getId(), OXYGEN_BOOSTED_COMBUSTION);
            helper.register(CENTRAL_MONITOR_MODULE_INSTALLED.getId(), CENTRAL_MONITOR_MODULE_INSTALLED);
            helper.register(LARGE_TURBINE_FULL_SPEED.getId(), LARGE_TURBINE_FULL_SPEED);
        });
    }
}
