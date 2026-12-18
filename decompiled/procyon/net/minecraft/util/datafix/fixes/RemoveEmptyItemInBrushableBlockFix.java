// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import net.minecraft.util.datafix.schemas.NamespacedSchema;
import java.util.Optional;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class RemoveEmptyItemInBrushableBlockFix extends NamedEntityWriteReadFix
{
    public RemoveEmptyItemInBrushableBlockFix(final Schema outputSchema) {
        super(outputSchema, false, "RemoveEmptyItemInSuspiciousBlockFix", References.BLOCK_ENTITY, "minecraft:brushable_block");
    }
    
    @Override
    protected <T> Dynamic<T> fix(final Dynamic<T> tag) {
        final Optional<Dynamic<T>> optional = tag.get("item").result();
        return (optional.isPresent() && isEmptyStack(optional.get())) ? tag.remove("item") : tag;
    }
    
    private static boolean isEmptyStack(final Dynamic<?> tag) {
        final String string = NamespacedSchema.ensureNamespaced(tag.get("id").asString("minecraft:air"));
        final int _int = tag.get("count").asInt(0);
        return string.equals("minecraft:air") || _int == 0;
    }
}
