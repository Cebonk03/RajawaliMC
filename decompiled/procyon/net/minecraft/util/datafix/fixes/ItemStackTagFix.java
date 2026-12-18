// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import java.util.function.UnaryOperator;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.Typed;
import java.util.function.Function;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.function.Predicate;
import com.mojang.datafixers.DataFix;

public abstract class ItemStackTagFix extends DataFix
{
    private final String name;
    private final Predicate<String> idFilter;
    
    public ItemStackTagFix(final Schema outputSchema, final String name, final Predicate<String> idFilter) {
        super(outputSchema, false);
        this.name = name;
        this.idFilter = idFilter;
    }
    
    public final TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        return this.fixTypeEverywhereTyped(this.name, type, createFixer(type, this.idFilter, this::fixItemStackTag));
    }
    
    public static UnaryOperator<Typed<?>> createFixer(final Type<?> type, final Predicate<String> filter, final UnaryOperator<Typed<?>> fixer) {
        final OpticFinder<Pair<String, String>> opticFinder = DSL.fieldFinder("id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString()));
        final OpticFinder<?> opticFinder2 = type.findField("tag");
        return (UnaryOperator<Typed<?>>)(typed -> {
            final Optional<Pair<String, String>> optional = typed.getOptional(opticFinder);
            return (optional.isPresent() && filter.test(optional.get().getSecond())) ? typed.updateTyped(opticFinder1, (Function)fixer) : typed;
        });
    }
    
    protected abstract Typed<?> fixItemStackTag(final Typed<?> p0);
}
