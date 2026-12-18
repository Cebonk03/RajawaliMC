// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.slot;

import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.MapCodec;
import java.util.Collection;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.function.Function;
import java.util.List;

public abstract class CompositeSlotSource implements SlotSource
{
    protected final List<SlotSource> terms;
    private final Function<LootContext, SlotCollection> compositeSlotSource;
    
    protected CompositeSlotSource(final List<SlotSource> terms) {
        this.terms = terms;
        this.compositeSlotSource = SlotSources.group(terms);
    }
    
    protected static <T extends CompositeSlotSource> MapCodec<T> createCodec(final Function<List<SlotSource>, T> mapper) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(SlotSources.CODEC.listOf().fieldOf("terms").forGetter(compositeSlotSource -> compositeSlotSource.terms)).apply(instance, mapper));
    }
    
    protected static <T extends CompositeSlotSource> Codec<T> createInlineCodec(final Function<List<SlotSource>, T> mapper) {
        return SlotSources.CODEC.listOf().xmap((Function<? super List<SlotSource>, ? extends T>)mapper, compositeSlotSource -> compositeSlotSource.terms);
    }
    
    @Override
    public abstract MapCodec<? extends CompositeSlotSource> codec();
    
    @Override
    public SlotCollection provide(final LootContext context) {
        return this.compositeSlotSource.apply(context);
    }
    
    @Override
    public void validate(final ValidationContext context) {
        super.validate(context);
        for (int i = 0; i < this.terms.size(); ++i) {
            this.terms.get(i).validate(context.forChild(new ProblemReporter.IndexedFieldPathElement("terms", i)));
        }
    }
}
