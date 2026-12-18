// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.serialization.Dynamic;
import java.util.function.Predicate;
import com.mojang.datafixers.schemas.Schema;

public abstract class ItemStackTagRemainderFix extends ItemStackTagFix
{
    public ItemStackTagRemainderFix(final Schema outputSchema, final String name, final Predicate<String> idFilter) {
        super(outputSchema, name, idFilter);
    }
    
    protected abstract <T> Dynamic<T> fixItemStackTag(final Dynamic<T> p0);
    
    @Override
    protected final Typed<?> fixItemStackTag(final Typed<?> data) {
        return (Typed<?>)data.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixItemStackTag);
    }
}
