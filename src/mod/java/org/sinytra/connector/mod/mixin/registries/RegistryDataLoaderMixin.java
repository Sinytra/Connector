package org.sinytra.connector.mod.mixin.registries;

import net.minecraft.resources.RegistryDataLoader;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.registries.DataPackRegistriesHooks;
import org.sinytra.connector.mod.ConnectorMod;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.List;

@Mixin(value = RegistryDataLoader.class, priority = 9999)
public abstract class RegistryDataLoaderMixin {
    @Shadow
    @Final
    @Mutable
    public static List<RegistryDataLoader.RegistryData<?>> WORLD_REGISTRIES;
    @Shadow
    @Final
    @Mutable
    public static List<RegistryDataLoader.RegistryData<?>> RELOADABLE_REGISTRIES;

    // Update trackers after the value of WORLD_REGISTRIES or RELOADABLE_REGISTRIES has changed
    // https://github.com/quiqueck/WorldWeaver/blob/8861dbf39c85cdafbaf2caab1783d11c26d78f44/wover-core-api/src/main/java/org/betterx/wover/core/mixin/registry/RegistryDataLoaderMixin.java#L28
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void postInitLast(CallbackInfo ci) {
        WORLD_REGISTRIES = connector$syncRegistryGroup("WORLD_REGISTRIES", WORLD_REGISTRIES);
        RELOADABLE_REGISTRIES = connector$syncRegistryGroup("RELOADABLE_REGISTRIES", RELOADABLE_REGISTRIES);
    }

    @Unique
    private static List<RegistryDataLoader.RegistryData<?>> connector$syncRegistryGroup(String name, List<RegistryDataLoader.RegistryData<?>> registries) {
        Object group = ObfuscationReflectionHelper.getPrivateValue(DataPackRegistriesHooks.class, null, name);
        DatapackRegistryGroupAccessor accessor = (DatapackRegistryGroupAccessor) group;
        List<RegistryDataLoader.RegistryData<?>> added = registries.stream()
            .filter(data -> !accessor.connector$getRegistryKeys().contains(data.key()))
            .toList();
        if (added.isEmpty()) {
            return registries;
        }
        ConnectorMod.LOGGER.info("Detected changes in {}, updating NeoForge references", name);
        added.forEach(accessor::connector$add);
        // Return a live view so that registries added by NeoForge mods later on are included as well
        return Collections.unmodifiableList(accessor.connector$getRegistryData());
    }
}
