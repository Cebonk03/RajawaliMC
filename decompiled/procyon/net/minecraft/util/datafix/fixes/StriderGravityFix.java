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

public class StriderGravityFix extends NamedEntityFix
{
    public StriderGravityFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "StriderGravityFix", References.ENTITY, "minecraft:strider");
    }
    
    public Dynamic<?> fixTag(final Dynamic<?> tag) {
        return tag.get("NoGravity").asBoolean(false) ? tag.set("NoGravity", tag.createBoolean(false)) : tag;
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag);
    }
}
