package org.leodreamer.sftcore.mixin.gregtech.data;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.data.tag.TagType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(value = TagPrefix.class, remap = false)
public interface TagPrefixAccessor {

    @Accessor("tags")
    List<TagType> sftcore$getTags();
}
