// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.OpticFinder;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.serialization.DynamicOps;
import java.util.function.Function;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import java.util.function.IntFunction;

public class EntityVariantFix extends NamedEntityFix
{
    private final String fieldName;
    private final IntFunction<String> idConversions;
    
    public EntityVariantFix(final Schema outputSchema, final String name, final DSL.TypeReference type, final String entityName, final String fieldName, final IntFunction<String> idConversions) {
        super(outputSchema, false, name, type, entityName);
        this.fieldName = fieldName;
        this.idConversions = idConversions;
    }
    
    private static <T> Dynamic<T> updateAndRename(final Dynamic<T> dynamic, final String fieldName, final String newFieldName, final Function<Dynamic<T>, Dynamic<T>> fixer) {
        return dynamic.map(object -> {
            final DynamicOps<Object> ops = dynamic.getOps();
            final Function<Object, Object> function = object1 -> fixer.apply(new Dynamic(ops, object1)).getValue();
            return ops.get(object, fieldName).map(object1 -> ops.set(object, newFieldName, function.apply(object1))).result().orElse(object);
        });
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> updateAndRename((Dynamic<Object>)dynamic, this.fieldName, "variant", dynamic1 -> DataFixUtils.orElse(dynamic1.asNumber().map(number -> dynamic1.createString(this.idConversions.apply(number.intValue()))).result(), dynamic1)));
    }
}
