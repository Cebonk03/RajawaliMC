// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.logging.LogUtils;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;

public class FunctionReference extends LootItemConditionalFunction
{
    private static final Logger LOGGER;
    public static final MapCodec<FunctionReference> CODEC;
    private final ResourceKey<LootItemFunction> name;
    
    private FunctionReference(final List<LootItemCondition> predicates, final ResourceKey<LootItemFunction> name) {
        super(predicates);
        this.name = name;
    }
    
    @Override
    public LootItemFunctionType<FunctionReference> getType() {
        return LootItemFunctions.REFERENCE;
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
    protected ItemStack run(final ItemStack stack, final LootContext context) {
        final LootItemFunction lootItemFunction = context.getResolver().get(this.name).map((Function<? super Holder.Reference<LootItemFunction>, ? extends LootItemFunction>)Holder::value).orElse(null);
        if (lootItemFunction == null) {
            FunctionReference.LOGGER.warn("Unknown function: {}", this.name.identifier());
            return stack;
        }
        final LootContext.VisitedEntry<?> visitedEntry = LootContext.createVisitedEntry(lootItemFunction);
        if (context.pushVisitedElement(visitedEntry)) {
            ItemStack var5;
            try {
                var5 = lootItemFunction.apply(stack, context);
            }
            finally {
                context.popVisitedElement(visitedEntry);
            }
            return var5;
        }
        FunctionReference.LOGGER.warn("Detected infinite loop in loot tables");
        return stack;
    }
    
    public static Builder<?> functionReference(final ResourceKey<LootItemFunction> key) {
        return LootItemConditionalFunction.simpleBuilder(list -> new FunctionReference(list, key));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((App<RecordCodecBuilder.Mu<LootItemConditionalFunction>, ResourceKey<Object>>)ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.ITEM_MODIFIER).fieldOf("name").forGetter(functionReference -> functionReference.name)).apply(instance, FunctionReference::new));
    }
}
