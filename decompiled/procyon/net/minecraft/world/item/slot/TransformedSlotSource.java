// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.slot;

import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;

public abstract class TransformedSlotSource implements SlotSource
{
    protected final SlotSource slotSource;
    
    protected TransformedSlotSource(final SlotSource slotSource) {
        this.slotSource = slotSource;
    }
    
    @Override
    public abstract MapCodec<? extends TransformedSlotSource> codec();
    
    protected static <T extends TransformedSlotSource> Products.P1<RecordCodecBuilder.Mu<T>, SlotSource> commonFields(final RecordCodecBuilder.Instance<T> instance) {
        return instance.group((App<RecordCodecBuilder.Mu<T>, SlotSource>)SlotSources.CODEC.fieldOf("slot_source").forGetter(transformedSlotSource -> transformedSlotSource.slotSource));
    }
    
    protected abstract SlotCollection transform(final SlotCollection p0);
    
    @Override
    public final SlotCollection provide(final LootContext context) {
        return this.transform(this.slotSource.provide(context));
    }
    
    @Override
    public void validate(final ValidationContext context) {
        super.validate(context);
        this.slotSource.validate(context.forChild(new ProblemReporter.FieldPathElement("slot_source")));
    }
}
