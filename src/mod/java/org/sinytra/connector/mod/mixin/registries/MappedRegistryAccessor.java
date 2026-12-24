package org.sinytra.connector.mod.mixin.registries;

import net.minecraft.core.MappedRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MappedRegistry.class)
public interface MappedRegistryAccessor {
    @Accessor
    boolean getFrozen();

    @Invoker
    void invokeUnfreeze(boolean clearTags);
}
