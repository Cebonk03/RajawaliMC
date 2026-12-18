// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import java.util.function.DoubleUnaryOperator;

public class EntityAttributeBaseValueFix extends NamedEntityFix
{
    private final String attributeId;
    private final DoubleUnaryOperator valueFixer;
    
    public EntityAttributeBaseValueFix(final Schema outputSchema, final String name, final String entityName, final String attributeId, final DoubleUnaryOperator valueFixer) {
        super(outputSchema, false, name, References.ENTITY, entityName);
        this.attributeId = attributeId;
        this.valueFixer = valueFixer;
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixValue);
    }
    
    private Dynamic<?> fixValue(final Dynamic<?> tag) {
        return tag.update("attributes", dynamic -> tag.createList(dynamic.asStream().map(dynamic1 -> {
            final String string = NamespacedSchema.ensureNamespaced(dynamic1.get("id").asString(""));
            if (!string.equals(this.attributeId)) {
                return dynamic1;
            }
            else {
                final double _double = dynamic1.get("base").asDouble(0.0);
                return dynamic1.set("base", dynamic1.createDouble(this.valueFixer.applyAsDouble(_double)));
            }
        })));
    }
}
