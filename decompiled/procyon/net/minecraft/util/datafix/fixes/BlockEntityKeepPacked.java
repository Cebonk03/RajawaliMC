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

public class BlockEntityKeepPacked extends NamedEntityFix
{
    public BlockEntityKeepPacked(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType, "BlockEntityKeepPacked", References.BLOCK_ENTITY, "DUMMY");
    }
    
    private static Dynamic<?> fixTag(final Dynamic<?> tag) {
        return tag.set("keepPacked", tag.createBoolean(true));
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)BlockEntityKeepPacked::fixTag);
    }
}
