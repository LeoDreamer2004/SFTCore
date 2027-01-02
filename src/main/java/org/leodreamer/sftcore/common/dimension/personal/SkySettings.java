package org.leodreamer.sftcore.common.dimension.personal;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Locale;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public record SkySettings(int color, Daylight daylight) {

    public enum Daylight implements StringRepresentable {

        SUN,
        MOON,
        CYCLE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final SkySettings DEFAULT = new SkySettings(0xC0D8FF, Daylight.SUN);
    static final MapCodec<SkySettings> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
            Codec.intRange(0, 0xFFFFFF).fieldOf("color").forGetter(SkySettings::color),
            StringRepresentable.fromEnum(Daylight::values).fieldOf("daylight").forGetter(SkySettings::daylight)
        ).apply(instance, SkySettings::new)
    );

    private static final AttachmentType<Integer> SKY_COLOR = AttachmentType.builder(DEFAULT::color)
        .sync(ByteBufCodecs.INT)
        .build();

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("sky_color"), () -> SKY_COLOR);
    }

    public static int color(Level level) {
        return level.getData(SKY_COLOR);
    }

    void sync(Level level) {
        level.setData(SKY_COLOR, color);
    }
}
