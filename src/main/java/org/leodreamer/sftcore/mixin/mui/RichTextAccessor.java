package org.leodreamer.sftcore.mixin.mui;

import brachy.modularui.drawable.text.RichText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(value = RichText.class, remap = false)
public interface RichTextAccessor {

    @Accessor("elements")
    List<Object> sftcore$elements();
}
