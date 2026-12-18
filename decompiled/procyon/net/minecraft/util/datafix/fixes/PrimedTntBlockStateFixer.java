// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Map;
import java.util.Optional;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class PrimedTntBlockStateFixer extends NamedEntityWriteReadFix
{
    public PrimedTntBlockStateFixer(final Schema outputSchema) {
        super(outputSchema, true, "PrimedTnt BlockState fixer", References.ENTITY, "minecraft:tnt");
    }
    
    private static <T> Dynamic<T> renameFuse(final Dynamic<T> tag) {
        final Optional<Dynamic<T>> optional = tag.get("Fuse").get().result();
        return optional.isPresent() ? tag.set("fuse", optional.get()) : tag;
    }
    
    private static <T> Dynamic<T> insertBlockState(final Dynamic<T> tag) {
        return tag.set("block_state", tag.createMap(Map.of(tag.createString("Name"), tag.createString("minecraft:tnt"))));
    }
    
    @Override
    protected <T> Dynamic<T> fix(final Dynamic<T> tag) {
        return (Dynamic<T>)renameFuse(insertBlockState((Dynamic<Object>)tag));
    }
}
