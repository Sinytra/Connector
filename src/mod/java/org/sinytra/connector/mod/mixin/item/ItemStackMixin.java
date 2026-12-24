package org.sinytra.connector.mod.mixin.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import org.sinytra.connector.mod.compat.ItemStackExtensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Function;

@Mixin(value = ItemStack.class, priority = 500)
public abstract class ItemStackMixin implements ItemStackExtensions {

    @ModifyArg(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;onItemUse(Lnet/minecraft/world/item/context/UseOnContext;Ljava/util/function/Function;)Lnet/minecraft/world/InteractionResult;"))
    private Function<UseOnContext, InteractionResult> applyUseOn(Function<UseOnContext, InteractionResult> callback) {
        return c -> {
            InteractionResult result = connector_useOn(c);
            return result != null ? result : callback.apply(c);
        };
    }

    @Unique
    public InteractionResult connector_useOn(UseOnContext context) {
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        BlockInWorld bow = new BlockInWorld(context.getLevel(), pos, false);
        Item item = ((ItemStack) (Object) this).getItem();
        return null;
    }
}
