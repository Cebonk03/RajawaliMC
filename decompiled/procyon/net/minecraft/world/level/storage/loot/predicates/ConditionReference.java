// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.logging.LogUtils;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;
import net.minecraft.resources.ResourceKey;

record ConditionReference(ResourceKey<LootItemCondition> name) implements LootItemCondition {
    private static final Logger LOGGER;
    public static final MapCodec<ConditionReference> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.REFERENCE;
    }
    
    @Override
    public void validate(final ValidationContext context) {
        if (!context.allowsReferences()) {
            context.reportProblem(new ValidationContext.ReferenceNotAllowedProblem(this.name));
        }
        else if (context.hasVisitedElement(this.name)) {
            context.reportProblem(new ValidationContext.RecursiveReferenceProblem(this.name));
        }
        else {
            super.validate(context);
            context.resolver().get(this.name).ifPresentOrElse(reference -> reference.value().validate(context.enterElement(new ProblemReporter.ElementReferencePathElement(this.name), this.name)), () -> context.reportProblem(new ValidationContext.MissingReferenceProblem(this.name)));
        }
    }
    
    @Override
    public boolean test(final LootContext context) {
        final LootItemCondition lootItemCondition = context.getResolver().get(this.name).map((Function<? super Holder.Reference<LootItemCondition>, ? extends LootItemCondition>)Holder.Reference::value).orElse(null);
        if (lootItemCondition == null) {
            ConditionReference.LOGGER.warn("Tried using unknown condition table called {}", this.name.identifier());
            return false;
        }
        final LootContext.VisitedEntry<?> visitedEntry = LootContext.createVisitedEntry(lootItemCondition);
        if (context.pushVisitedElement(visitedEntry)) {
            boolean var4;
            try {
                var4 = lootItemCondition.test(context);
            }
            finally {
                context.popVisitedElement(visitedEntry);
            }
            return var4;
        }
        ConditionReference.LOGGER.warn("Detected infinite loop in loot tables");
        return false;
    }
    
    public static Builder conditionReference(final ResourceKey<LootItemCondition> name) {
        return () -> new ConditionReference(name);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.PREDICATE).fieldOf("name").forGetter(ConditionReference::name)).apply(instance, ConditionReference::new));
    }
}
