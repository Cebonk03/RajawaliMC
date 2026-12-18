// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public abstract class SimpleEntityRenameFix extends EntityRenameFix
{
    public SimpleEntityRenameFix(final String name, final Schema outputSchema, final boolean changesType) {
        super(name, outputSchema, changesType);
    }
    
    @Override
    protected Pair<String, Typed<?>> fix(final String entityName, final Typed<?> typed) {
        final Pair<String, Dynamic<?>> newNameAndTag = this.getNewNameAndTag(entityName, (Dynamic<?>)typed.getOrCreate((OpticFinder)DSL.remainderFinder()));
        return Pair.of(newNameAndTag.getFirst(), typed.set((OpticFinder)DSL.remainderFinder(), (Object)newNameAndTag.getSecond()));
    }
    
    protected abstract Pair<String, Dynamic<?>> getNewNameAndTag(final String p0, final Dynamic<?> p1);
}
