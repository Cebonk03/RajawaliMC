// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.LootContextUser;

public interface LootItemFunction extends LootContextUser, BiFunction<ItemStack, LootContext, ItemStack>
{
    LootItemFunctionType<? extends LootItemFunction> getType();
    
    default Consumer<ItemStack> decorate(final BiFunction<ItemStack, LootContext, ItemStack> stackModification, final Consumer<ItemStack> originalConsumer, final LootContext lootContext) {
        return stack -> originalConsumer.accept(stackModification.apply(stack, lootContext));
    }
    
    public interface Builder
    {
        LootItemFunction build();
    }
}
