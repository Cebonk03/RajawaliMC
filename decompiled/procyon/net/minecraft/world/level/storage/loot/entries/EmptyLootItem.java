// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import com.mojang.serialization.MapCodec;

public class EmptyLootItem extends LootPoolSingletonContainer
{
    public static final MapCodec<EmptyLootItem> CODEC;
    
    private EmptyLootItem(final int weight, final int quality, final List<LootItemCondition> conditions, final List<LootItemFunction> functions) {
        super(weight, quality, conditions, functions);
    }
    
    @Override
    public LootPoolEntryType getType() {
        return LootPoolEntries.EMPTY;
    }
    
    public void createItemStack(final Consumer<ItemStack> stackConsumer, final LootContext lootContext) {
    }
    
    public static Builder<?> emptyItem() {
        return LootPoolSingletonContainer.simpleBuilder(EmptyLootItem::new);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootPoolSingletonContainer.singletonFields((RecordCodecBuilder.Instance<LootPoolSingletonContainer>)instance).apply(instance, EmptyLootItem::new));
    }
}
