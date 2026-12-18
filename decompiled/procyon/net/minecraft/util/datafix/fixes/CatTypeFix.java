// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class CatTypeFix extends NamedEntityFix
{
    public CatTypeFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "CatTypeFix", References.ENTITY, "minecraft:cat");
    }
    
    public Dynamic<?> fixTag(final Dynamic<?> dynamic) {
        return (dynamic.get("CatType").asInt(0) == 9) ? dynamic.set("CatType", dynamic.createInt(10)) : dynamic;
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag);
    }
}
