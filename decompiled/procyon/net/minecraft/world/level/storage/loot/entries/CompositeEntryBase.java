// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.Products;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import java.util.Objects;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.util.ProblemReporter;

public abstract class CompositeEntryBase extends LootPoolEntryContainer
{
    public static final ProblemReporter.Problem NO_CHILDREN_PROBLEM;
    protected final List<LootPoolEntryContainer> children;
    private final ComposableEntryContainer composedChildren;
    
    protected CompositeEntryBase(final List<LootPoolEntryContainer> children, final List<LootItemCondition> conditions) {
        super(conditions);
        this.children = children;
        this.composedChildren = this.compose(children);
    }
    
    @Override
    public void validate(final ValidationContext validationContext) {
        super.validate(validationContext);
        if (this.children.isEmpty()) {
            validationContext.reportProblem(CompositeEntryBase.NO_CHILDREN_PROBLEM);
        }
        for (int i = 0; i < this.children.size(); ++i) {
            this.children.get(i).validate(validationContext.forChild(new ProblemReporter.IndexedFieldPathElement("children", i)));
        }
    }
    
    protected abstract ComposableEntryContainer compose(final List<? extends ComposableEntryContainer> p0);
    
    @Override
    public final boolean expand(final LootContext lootContext, final Consumer<LootPoolEntry> entryConsumer) {
        return this.canRun(lootContext) && this.composedChildren.expand(lootContext, entryConsumer);
    }
    
    public static <T extends CompositeEntryBase> MapCodec<T> createCodec(final CompositeEntryConstructor<T> factory) {
        return RecordCodecBuilder.mapCodec(instance -> {
            instance.group(LootPoolEntries.CODEC.listOf().optionalFieldOf("children", List.of()).forGetter(compositeEntryBase -> compositeEntryBase.children)).and(LootPoolEntryContainer.commonFields((RecordCodecBuilder.Instance<LootPoolEntryContainer>)instance).t1());
            Objects.requireNonNull(factory);
            final Products.P2 p;
            return p.apply(instance, factory::create);
        });
    }
    
    static {
        NO_CHILDREN_PROBLEM = new ProblemReporter.Problem() {
            @Override
            public String description() {
                return "Empty children list";
            }
        };
    }
    
    @FunctionalInterface
    public interface CompositeEntryConstructor<T extends CompositeEntryBase>
    {
        T create(final List<LootPoolEntryContainer> p0, final List<LootItemCondition> p1);
    }
}
