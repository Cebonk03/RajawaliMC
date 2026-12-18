// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.world.item.slot.SlotSources;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.item.slot.SlotSource;
import com.mojang.serialization.MapCodec;

public class SlotLoot extends LootPoolSingletonContainer
{
    public static final MapCodec<SlotLoot> CODEC;
    private final SlotSource slotSource;
    
    private SlotLoot(final SlotSource slotSource, final int weight, final int quality, final List<LootItemCondition> conditions, final List<LootItemFunction> functions) {
        super(weight, quality, conditions, functions);
        this.slotSource = slotSource;
    }
    
    @Override
    public LootPoolEntryType getType() {
        return LootPoolEntries.SLOTS;
    }
    
    public void createItemStack(final Consumer<ItemStack> stackConsumer, final LootContext lootContext) {
        this.slotSource.provide(lootContext).itemCopies().filter(itemStack -> !itemStack.isEmpty()).forEach(stackConsumer);
    }
    
    @Override
    public void validate(final ValidationContext validationContext) {
        super.validate(validationContext);
        this.slotSource.validate(validationContext.forChild(new ProblemReporter.FieldPathElement("slot_source")));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(SlotSources.CODEC.fieldOf("slot_source").forGetter(slotLoot -> slotLoot.slotSource)).and(LootPoolSingletonContainer.singletonFields((RecordCodecBuilder.Instance<LootPoolSingletonContainer>)instance)).apply(instance, SlotLoot::new));
    }
}
