// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.ValidationContext;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import com.mojang.datafixers.util.Either;
import net.minecraft.util.ProblemReporter;
import com.mojang.serialization.MapCodec;

public class NestedLootTable extends LootPoolSingletonContainer
{
    public static final MapCodec<NestedLootTable> CODEC;
    public static final ProblemReporter.PathElement INLINE_LOOT_TABLE_PATH_ELEMENT;
    private final Either<ResourceKey<LootTable>, LootTable> contents;
    
    private NestedLootTable(final Either<ResourceKey<LootTable>, LootTable> contents, final int weight, final int quality, final List<LootItemCondition> conditions, final List<LootItemFunction> functions) {
        super(weight, quality, conditions, functions);
        this.contents = contents;
    }
    
    @Override
    public LootPoolEntryType getType() {
        return LootPoolEntries.LOOT_TABLE;
    }
    
    public void createItemStack(final Consumer<ItemStack> stackConsumer, final LootContext lootContext) {
        this.contents.map(resourceKey -> lootContext.getResolver().get((ResourceKey<Object>)resourceKey).map((Function<? super Holder.Reference<Object>, ? extends LootTable>)Holder::value).orElse(LootTable.EMPTY), lootTable -> lootTable).getRandomItemsRaw(lootContext, stackConsumer);
    }
    
    @Override
    public void validate(final ValidationContext validationContext) {
        final Optional<ResourceKey<LootTable>> optional = this.contents.left();
        if (optional.isPresent()) {
            final ResourceKey<LootTable> resourceKey = optional.get();
            if (!validationContext.allowsReferences()) {
                validationContext.reportProblem(new ValidationContext.ReferenceNotAllowedProblem(resourceKey));
                return;
            }
            if (validationContext.hasVisitedElement(resourceKey)) {
                validationContext.reportProblem(new ValidationContext.RecursiveReferenceProblem(resourceKey));
                return;
            }
        }
        super.validate(validationContext);
        this.contents.ifLeft(resourceKey1 -> validationContext.resolver().get((ResourceKey<Object>)resourceKey1).ifPresentOrElse(reference -> reference.value().validate(validationContext.enterElement(new ProblemReporter.ElementReferencePathElement(resourceKey1), resourceKey1)), () -> validationContext.reportProblem(new ValidationContext.MissingReferenceProblem(resourceKey1)))).ifRight(lootTable -> lootTable.validate(validationContext.forChild(NestedLootTable.INLINE_LOOT_TABLE_PATH_ELEMENT)));
    }
    
    public static Builder<?> lootTableReference(final ResourceKey<LootTable> lootTable) {
        return LootPoolSingletonContainer.simpleBuilder((weight, quality, conditions, functions) -> new NestedLootTable((Either<ResourceKey<LootTable>, LootTable>)Either.left(lootTable), weight, quality, conditions, functions));
    }
    
    public static Builder<?> inlineLootTable(final LootTable lootTable) {
        return LootPoolSingletonContainer.simpleBuilder((weight, quality, conditions, functions) -> new NestedLootTable(Either.right(lootTable), weight, quality, conditions, functions));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.either(LootTable.KEY_CODEC, LootTable.DIRECT_CODEC).fieldOf("value").forGetter(lootTable -> lootTable.contents)).and(LootPoolSingletonContainer.singletonFields((RecordCodecBuilder.Instance<LootPoolSingletonContainer>)instance)).apply(instance, NestedLootTable::new));
        INLINE_LOOT_TABLE_PATH_ELEMENT = new ProblemReporter.PathElement() {
            @Override
            public String get() {
                return "->{inline}";
            }
        };
    }
}
