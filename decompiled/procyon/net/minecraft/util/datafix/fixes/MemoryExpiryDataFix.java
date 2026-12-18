// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Map;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class MemoryExpiryDataFix extends NamedEntityFix
{
    public MemoryExpiryDataFix(final Schema outputSchema, final String entityName) {
        super(outputSchema, false, "Memory expiry data fix (" + entityName, References.ENTITY, entityName);
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag);
    }
    
    public Dynamic<?> fixTag(final Dynamic<?> tag) {
        return tag.update("Brain", this::updateBrain);
    }
    
    private Dynamic<?> updateBrain(final Dynamic<?> brainTag) {
        return brainTag.update("memories", this::updateMemories);
    }
    
    private Dynamic<?> updateMemories(final Dynamic<?> memoriesTag) {
        return memoriesTag.updateMapValues(this::updateMemoryEntry);
    }
    
    private Pair<Dynamic<?>, Dynamic<?>> updateMemoryEntry(final Pair<Dynamic<?>, Dynamic<?>> memory) {
        return memory.mapSecond((Function<? super Dynamic<?>, ? extends Dynamic<?>>)this::wrapMemoryValue);
    }
    
    private Dynamic<?> wrapMemoryValue(final Dynamic<?> memory) {
        return memory.createMap(ImmutableMap.of(memory.createString("value"), memory));
    }
}
