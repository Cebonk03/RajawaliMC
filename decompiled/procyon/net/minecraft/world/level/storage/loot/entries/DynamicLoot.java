// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.MapCodec;

public class DynamicLoot extends LootPoolSingletonContainer
{
    public static final MapCodec<DynamicLoot> CODEC;
    private final Identifier name;
    
    private DynamicLoot(final Identifier name, final int weight, final int quality, final List<LootItemCondition> conditions, final List<LootItemFunction> functions) {
        super(weight, quality, conditions, functions);
        this.name = name;
    }
    
    @Override
    public LootPoolEntryType getType() {
        return LootPoolEntries.DYNAMIC;
    }
    
    public void createItemStack(final Consumer<ItemStack> stackConsumer, final LootContext lootContext) {
        lootContext.addDynamicDrops(this.name, stackConsumer);
    }
    
    public static Builder<?> dynamicEntry(final Identifier dynamicDropsName) {
        return LootPoolSingletonContainer.simpleBuilder((weight, quality, conditions, functions) -> new DynamicLoot(dynamicDropsName, weight, quality, conditions, functions));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.fieldOf("name").forGetter(dynamicLoot -> dynamicLoot.name)).and(LootPoolSingletonContainer.singletonFields((RecordCodecBuilder.Instance<LootPoolSingletonContainer>)instance)).apply(instance, DynamicLoot::new));
    }
}
