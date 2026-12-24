package org.sinytra.connector.mod.mixin.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;
import java.util.Set;

@Mixin(targets = "net.neoforged.neoforge.registries.DataPackRegistriesHooks$DatapackRegistryGroup")
public interface DatapackRegistryGroupAccessor {
    @Accessor("registryData")
    List<RegistryDataLoader.RegistryData<?>> connector$getRegistryData();

    @Accessor("registryKeys")
    Set<ResourceKey<? extends Registry<?>>> connector$getRegistryKeys();

    @Invoker("add")
    void connector$add(RegistryDataLoader.RegistryData<?> data);
}
