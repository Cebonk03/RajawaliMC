// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class FilteredSignsFix extends NamedEntityWriteReadFix
{
    public FilteredSignsFix(final Schema outputSchema) {
        super(outputSchema, false, "Remove filtered text from signs", References.BLOCK_ENTITY, "minecraft:sign");
    }
    
    @Override
    protected <T> Dynamic<T> fix(final Dynamic<T> tag) {
        return tag.remove("FilteredText1").remove("FilteredText2").remove("FilteredText3").remove("FilteredText4");
    }
}
