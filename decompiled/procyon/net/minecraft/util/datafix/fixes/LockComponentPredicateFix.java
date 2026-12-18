// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.google.common.escape.Escapers;
import java.util.Optional;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.google.common.escape.Escaper;

public class LockComponentPredicateFix extends DataComponentRemainderFix
{
    public static final Escaper ESCAPER;
    
    public LockComponentPredicateFix(final Schema outputSchema) {
        super(outputSchema, "LockComponentPredicateFix", "minecraft:lock");
    }
    
    @Override
    protected <T> Dynamic<T> fixComponent(final Dynamic<T> component) {
        return (Dynamic<T>)fixLock((Dynamic<Object>)component);
    }
    
    public static <T> Dynamic<T> fixLock(final Dynamic<T> tag) {
        final Optional<String> optional = tag.asString().result();
        if (optional.isEmpty()) {
            return null;
        }
        if (optional.get().isEmpty()) {
            return null;
        }
        final Dynamic<T> dynamic = tag.createString("\"" + LockComponentPredicateFix.ESCAPER.escape(optional.get()));
        final Dynamic<T> dynamic2 = tag.emptyMap().set("minecraft:custom_name", dynamic);
        return tag.emptyMap().set("components", dynamic2);
    }
    
    static {
        ESCAPER = Escapers.builder().addEscape('\"', "\\\"").addEscape('\\', "\\\\").build();
    }
}
