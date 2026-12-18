// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public abstract class AbstractBlockPropertyFix extends DataFix
{
    private final String name;
    
    public AbstractBlockPropertyFix(final Schema outputSchema, final String name) {
        super(outputSchema, false);
        this.name = name;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped(this.name, this.getInputSchema().getType(References.BLOCK_STATE), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixBlockState));
    }
    
    private Dynamic<?> fixBlockState(final Dynamic<?> tag) {
        final Optional<String> optional = tag.get("Name").asString().result().map((Function<? super String, ? extends String>)NamespacedSchema::ensureNamespaced);
        return (optional.isPresent() && this.shouldFix(optional.get())) ? tag.update("Properties", dynamic -> this.fixProperties(optional.get(), (Dynamic<Object>)dynamic)) : tag;
    }
    
    protected abstract boolean shouldFix(final String p0);
    
    protected abstract <T> Dynamic<T> fixProperties(final String p0, final Dynamic<T> p1);
}
