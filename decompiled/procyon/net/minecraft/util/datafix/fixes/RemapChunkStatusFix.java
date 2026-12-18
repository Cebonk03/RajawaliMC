// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import java.util.Objects;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.OpticFinder;
import java.util.function.Function;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.function.UnaryOperator;
import com.mojang.datafixers.DataFix;

public class RemapChunkStatusFix extends DataFix
{
    private final String name;
    private final UnaryOperator<String> mapper;
    
    public RemapChunkStatusFix(final Schema outputSchema, final String name, final UnaryOperator<String> mapper) {
        super(outputSchema, false);
        this.name = name;
        this.mapper = mapper;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped(this.name, this.getInputSchema().getType(References.CHUNK), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("Status", this::fixStatus).update("below_zero_retrogen", dynamic1 -> dynamic1.update("target_status", this::fixStatus))));
    }
    
    private <T> Dynamic<T> fixStatus(final Dynamic<T> dynamic) {
        final Optional<Object> map = dynamic.asString().result().map((Function<? super String, ?>)NamespacedSchema::ensureNamespaced).map((Function<? super Object, ?>)this.mapper);
        Objects.requireNonNull(dynamic);
        final Optional<Dynamic<T>> optional = (Optional<Dynamic<T>>)map.map((Function<? super Object, ?>)dynamic::createString);
        return DataFixUtils.orElse(optional, dynamic);
    }
}
