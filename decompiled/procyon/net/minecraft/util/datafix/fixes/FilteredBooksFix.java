// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.Util;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class FilteredBooksFix extends ItemStackTagFix
{
    public FilteredBooksFix(final Schema outputSchema) {
        super(outputSchema, "Remove filtered text from books", string -> string.equals("minecraft:writable_book") || string.equals("minecraft:written_book"));
    }
    
    @Override
    protected Typed<?> fixItemStackTag(final Typed<?> data) {
        return Util.writeAndReadTypedOrThrow(data, (Type<?>)data.getType(), dynamic -> dynamic.remove("filtered_title").remove("filtered_pages"));
    }
}
