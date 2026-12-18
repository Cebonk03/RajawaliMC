// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import java.util.Optional;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public abstract class DataComponentRemainderFix extends DataFix
{
    private final String name;
    private final String componentId;
    private final String newComponentId;
    
    public DataComponentRemainderFix(final Schema outputSchema, final String name, final String componentId) {
        this(outputSchema, name, componentId, componentId);
    }
    
    public DataComponentRemainderFix(final Schema outputSchema, final String name, final String componentId, final String newComponentId) {
        super(outputSchema, false);
        this.name = name;
        this.componentId = componentId;
        this.newComponentId = newComponentId;
    }
    
    public final TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.DATA_COMPONENTS);
        return this.fixTypeEverywhereTyped(this.name, type, typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            final Optional<? extends Dynamic<?>> optional = dynamic.get(this.componentId).result();
            if (optional.isEmpty()) {
                return dynamic;
            }
            else {
                final Dynamic<?> dynamic2 = this.fixComponent((Dynamic<?>)optional.get());
                return dynamic.remove(this.componentId).setFieldIfPresent(this.newComponentId, Optional.ofNullable(dynamic2));
            }
        }));
    }
    
    protected abstract <T> Dynamic<T> fixComponent(final Dynamic<T> p0);
}
