// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;

public class LootItem extends LootPoolSingletonContainer
{
    public static final MapCodec<LootItem> CODEC;
    private final Holder<Item> item;
    
    private LootItem(final Holder<Item> item, final int weight, final int quality, final List<LootItemCondition> conditions, final List<LootItemFunction> functions) {
        super(weight, quality, conditions, functions);
        this.item = item;
    }
    
    @Override
    public LootPoolEntryType getType() {
        return LootPoolEntries.ITEM;
    }
    
    public void createItemStack(final Consumer<ItemStack> stackConsumer, final LootContext lootContext) {
        stackConsumer.accept(new ItemStack(this.item));
    }
    
    public static Builder<?> lootTableItem(final ItemLike item) {
        return LootPoolSingletonContainer.simpleBuilder((weight, quality, conditions, functions) -> new LootItem(item.asItem().builtInRegistryHolder(), weight, quality, conditions, functions));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Item.CODEC.fieldOf("name").forGetter(lootItem -> lootItem.item)).and(LootPoolSingletonContainer.singletonFields((RecordCodecBuilder.Instance<LootPoolSingletonContainer>)instance)).apply(instance, LootItem::new));
    }
}
