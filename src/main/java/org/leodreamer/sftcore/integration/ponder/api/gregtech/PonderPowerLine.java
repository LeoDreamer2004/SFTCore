package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.common.blockentity.CableBlockEntity;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.catnip.platform.CatnipClientServices;
import net.createmod.ponder.api.ParticleEmitter;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PonderPowerLine {

    public static final int PULSE_TICKS = 8;

    private final BlockPos source;
    private final Direction direction;
    private final int length;
    private final ParticleEmitter energy;

    public PonderPowerLine(BlockPos source, BlockPos target) {
        var delta = target.subtract(source);
        direction = Direction.getNearest(delta.getX(), delta.getY(), delta.getZ());
        length = source.distManhattan(target) - 1;
        if (
            length < 1 || !direction.getAxis().isHorizontal() || !source.relative(direction, length + 1).equals(target)
        ) {
            throw new IllegalArgumentException("Expected a straight horizontal cable between two machines");
        }
        this.source = source;
        energy = createEmitter();
    }

    public static void placeMachine(SFTSceneBuilder scene, BlockPos pos, MetaMachineBlock machine, Direction facing) {
        scene.world()
            .setBlock(pos, machine.defaultBlockState().setValue(machine.getRotationState().property, facing));
    }

    public Selection connect(
        SFTSceneBuilder scene, SceneBuildingUtil util, Holder<TagPrefix> prefix, Holder<Material> material
    ) {
        return connect(scene, util, prefix, material, 1, length);
    }

    public Selection connect(
        SFTSceneBuilder scene, SceneBuildingUtil util, Holder<TagPrefix> prefix, Holder<Material> material,
        int first, int last
    ) {
        var cables = util.select().fromTo(source.relative(direction, first), source.relative(direction, last));
        var cable = ChemicalHelper.getBlockOrThrow(prefix, material);
        scene.world().setBlocks(cables, cable.defaultBlockState());
        int connections = (1 << direction.ordinal()) | (1 << direction.getOpposite().ordinal());
        for (int i = first; i <= last; i++) {
            scene.world().modifyBlockEntity(
                source.relative(direction, i), CableBlockEntity.class,
                pipe -> pipe.setConnections(connections)
            );
        }
        redraw(scene);
        return cables;
    }

    public static void branch(SFTSceneBuilder scene, BlockPos junction, Direction side) {
        scene.world().modifyBlockEntity(
            junction, CableBlockEntity.class,
            cable -> cable.setConnections(cable.getConnections() | (1 << side.ordinal()))
        );
        redraw(scene);
    }

    public static void stall(SFTSceneBuilder scene, BlockPos pos) {
        scene.world().setMachineStatus(pos, RecipeLogic.Status.WAITING);
        scene.overlay().showControls(Vec3.atBottomCenterOf(pos.above()), Pointing.DOWN, 45)
            .showing(
                (graphics, x, y) -> graphics.blit(
                    GTGuiTextures.INDICATOR_NO_ENERGY.location, x - 1, y - 1, 0, 0, 18, 18, 18, 18
                )
            );
    }

    private static void redraw(SFTSceneBuilder scene) {
        scene.addInstruction(ponder -> ponder.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw));
    }

    public static void burn(SFTSceneBuilder scene, BlockPos pos) {
        var center = Vec3.atCenterOf(pos);
        scene.effects().emitParticles(
            center, scene.effects().particleEmitterWithinBlockSpace(
                ParticleTypes.FLAME, new Vec3(0, 0.04, 0)
            ), 1, 22
        );
        scene.idle(18);
        scene.world().destroyBlock(pos);
        scene.effects().emitParticles(
            center, scene.effects().simpleParticleEmitter(
                ParticleTypes.LARGE_SMOKE, new Vec3(0, 0.07, 0)
            ), 1, 15
        );
        scene.idle(24);
    }

    public Vec3 outlet() {
        return Vec3.atCenterOf(source).relative(direction, 0.5);
    }

    public Vec3 center() {
        return outlet().relative(direction, length / 2.0);
    }

    public void transmit(SFTSceneBuilder scene, int ticks) {
        transmit(scene, ticks, 1);
    }

    public void transmit(SFTSceneBuilder scene, int ticks, int amps) {
        transmitTogether(scene, ticks, amps, this);
    }

    public static void transmitTogether(SFTSceneBuilder scene, int ticks, int ampsPerLine, PonderPowerLine... lines) {
        for (int remaining = ticks; remaining > 0; remaining -= PULSE_TICKS) {
            for (var line : lines) {
                line.pulse(scene, ampsPerLine);
            }
            scene.idle(Math.min(PULSE_TICKS, remaining));
        }
    }

    public void pulse(SFTSceneBuilder scene, int amps) {
        var start = outlet().add(0, 0.27, 0);
        for (int i = 0; i < amps; i++) {
            scene.effects().emitParticles(start.add(0, i * 0.16, 0), energy, 1, 1);
        }
    }

    private ParticleEmitter createEmitter() {
        // Horizontal sparks accelerate by 1.1 and retain 96% velocity each tick.
        double factor = 1.1 * 0.96;
        double speed = length * (factor - 1) / (Math.pow(factor, PULSE_TICKS) - 1);
        var motion = Vec3.atLowerCornerOf(direction.getNormal()).scale(speed);
        return (world, x, y, z) -> {
            var level = Minecraft.getInstance().level;
            if (level == null) {
                return;
            }
            var spark = CatnipClientServices.CLIENT_HOOKS.createParticleFromData(
                ParticleTypes.ELECTRIC_SPARK, level, x, y, z, 0, 0, 0
            );
            if (spark != null) {
                spark.setParticleSpeed(motion.x, motion.y, motion.z);
                spark.setLifetime(PULSE_TICKS);
                spark.setColor(1, 0.84f, 0.15f);
                world.addParticle(spark);
            }
        };
    }
}
