package org.leodreamer.sftcore.common.cover;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record WirelessTransferTarget(GlobalPos pos, Direction side, String blockName) {

    public static final Codec<WirelessTransferTarget> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            GlobalPos.CODEC.fieldOf("pos").forGetter(WirelessTransferTarget::pos),
            Direction.CODEC.fieldOf("side").forGetter(WirelessTransferTarget::side),
            Codec.STRING.fieldOf("block").forGetter(WirelessTransferTarget::blockName)
        ).apply(instance, WirelessTransferTarget::new)
    );
}
