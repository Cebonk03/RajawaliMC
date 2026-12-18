// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class InvalidBlockEntityLockFix extends DataFix
{
    public InvalidBlockEntityLockFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("BlockEntityLockToComponentFix", this.getInputSchema().getType(References.BLOCK_ENTITY), typed -> typed.update((OpticFinder)DSL.remainderFinder(), tag -> {
            final Optional optional = tag.get("lock").result();
            if (optional.isEmpty()) {
                return tag;
            }
            else {
                final Dynamic<?> dynamic = InvalidLockComponentFix.fixLock((Dynamic<?>)optional.get());
                return (dynamic != null) ? tag.set("lock", dynamic) : tag.remove("lock");
            }
        }));
    }
}
